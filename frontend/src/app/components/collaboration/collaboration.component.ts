import { Component, OnInit, OnDestroy } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { WebSocketService, Message, UserInfo } from '../../services/websocket.service';
import { Subscription } from 'rxjs';

@Component({
  selector: 'app-collaboration',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './collaboration.component.html',
  styleUrls: ['./collaboration.component.css']
})
export class CollaborationComponent implements OnInit, OnDestroy {
  userName: string = '';
  userId: string = '';
  sessionId: string = '';
  users: UserInfo[] = [];
  selectedNumbers: { [key: string]: number } = {};
  availableNumbers = [1, 3, 5];
  votesRevealed: boolean = false;
  private subscription?: Subscription;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private webSocketService: WebSocketService
  ) {}

  async ngOnInit() {
    this.userName = this.route.snapshot.queryParams['name'] || 'Anonymous';
    
    if (!this.userName) {
      this.router.navigate(['/']);
      return;
    }

    try {
      await this.webSocketService.connect();
      
      // Subscribe to messages BEFORE joining to ensure we receive our own USER_JOINED message
      this.subscription = this.webSocketService.message$.subscribe((message: Message) => {
        this.handleMessage(message);
      });
      
      // Now join the session
      this.webSocketService.joinSession(this.userName);
    } catch (error) {
      console.error('Failed to connect:', error);
      alert('Failed to connect to server. Please try again.');
    }
  }

  ngOnDestroy() {
    if (this.subscription) {
      this.subscription.unsubscribe();
    }
    if (this.sessionId && this.userId) {
      this.webSocketService.leaveSession(this.sessionId, this.userId);
    }
    this.webSocketService.disconnect();
  }

  handleMessage(message: Message) {
    switch (message.type) {
      case 'USER_JOINED':
        // Only set userId and sessionId if we don't have them yet (first time joining)
        // This prevents overwriting our own userId when other users join
        if (!this.userId && !this.sessionId) {
          this.sessionId = message.sessionId || '';
          this.userId = message.userId || '';
          // Update userName to the unique name assigned by backend (in case it was modified for uniqueness)
          if (message.userName) {
            this.userName = message.userName;
          }
          console.log('USER_JOINED - My userId:', this.userId, 'userName:', this.userName);
        } else {
          console.log('USER_JOINED - Another user joined:', message.userName, 'userId:', message.userId);
        }
        // Always update users list and selections for all users
        if (message.users) {
          this.users = message.users;
        }
        if (message.allSelections) {
          this.selectedNumbers = { ...message.allSelections };
        }
        // Update flip state if provided
        if (message.votesRevealed !== undefined) {
          this.votesRevealed = message.votesRevealed;
        }
        break;
      case 'NUMBER_SELECTED':
        // Use allSelections from backend as source of truth (complete state)
        if (message.allSelections) {
          this.selectedNumbers = { ...message.allSelections };
        } else if (message.userId && message.selectedNumber !== undefined) {
          // Fallback: update just this user's selection if allSelections not provided
          this.selectedNumbers = { ...this.selectedNumbers, [message.userId]: message.selectedNumber };
        }
        if (message.users) {
          this.users = message.users;
        }
        console.log('NUMBER_SELECTED - userId:', message.userId, 'userName:', message.userName, 'number:', message.selectedNumber);
        console.log('  allSelections from backend:', message.allSelections);
        console.log('  updated selectedNumbers:', this.selectedNumbers);
        console.log('  users array:', this.users.map(u => ({id: u.id, name: u.name, selectedNumber: u.selectedNumber})));
        break;
      case 'VOTES_FLIPPED':
        if (message.votesRevealed !== undefined) {
          this.votesRevealed = message.votesRevealed;
        }
        if (message.users) {
          this.users = message.users;
        }
        if (message.allSelections) {
          this.selectedNumbers = { ...message.allSelections };
        }
        console.log('VOTES_FLIPPED - votesRevealed:', this.votesRevealed);
        break;
      case 'USER_LEFT':
        if (message.users) {
          this.users = message.users;
        }
        if (message.allSelections) {
          this.selectedNumbers = { ...message.allSelections };
        }
        break;
    }
  }

  selectNumber(number: number) {
    console.log('selectNumber called - sessionId:', this.sessionId, 'userId:', this.userId, 'number:', number);
    if (this.sessionId && this.userId) {
      console.log('Sending selectNumber to backend');
      this.webSocketService.selectNumber(this.sessionId, this.userId, this.userName, number);
    } else {
      console.error('Cannot select number - missing sessionId or userId', {sessionId: this.sessionId, userId: this.userId});
    }
  }

  isNumberSelectedByUser(number: number, userId: string): boolean {
    return this.selectedNumbers[userId] === number;
  }

  getUserSelection(userId: string): number | undefined {
    return this.selectedNumbers[userId];
  }

  isMySelection(number: number): boolean {
    return this.selectedNumbers[this.userId] === number;
  }

  isSelectedByAnyone(number: number): boolean {
    return Object.values(this.selectedNumbers).includes(number);
  }

  getUsersWhoSelected(number: number): UserInfo[] {
    if (!this.votesRevealed) {
      return [];
    }
    const usersWhoSelected = this.users.filter(user => {
      const userSelection = this.selectedNumbers[user.id];
      return userSelection === number;
    });
    return usersWhoSelected;
  }

  hasUserVoted(userId: string): boolean {
    return this.selectedNumbers[userId] !== undefined;
  }

  flipVotes() {
    if (this.sessionId) {
      this.webSocketService.flipVotes(this.sessionId);
    }
  }
}

