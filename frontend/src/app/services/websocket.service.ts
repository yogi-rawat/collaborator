import { Injectable } from '@angular/core';
import { Subject, Observable } from 'rxjs';
import * as SockJS from 'sockjs-client';
import { Client } from '@stomp/stompjs';

export interface Message {
  type: string;
  sessionId?: string;
  userId?: string;
  userName?: string;
  selectedNumber?: number;
  allSelections?: { [key: string]: number };
  users?: UserInfo[];
  votesRevealed?: boolean;
}

export interface UserInfo {
  id: string;
  name: string;
  selectedNumber?: number;
}

@Injectable({
  providedIn: 'root'
})
export class WebSocketService {
  private stompClient: Client | null = null;
  private messageSubject = new Subject<Message>();
  public message$: Observable<Message> = this.messageSubject.asObservable();
  private connected = false;

  constructor() {}

  connect(): Promise<void> {
    return new Promise((resolve, reject) => {
      this.stompClient = new Client({
        webSocketFactory: () => new SockJS('http://localhost:8080/ws') as any,
        debug: (str) => {
          // Disable debug messages
        },
        reconnectDelay: 5000,
        heartbeatIncoming: 4000,
        heartbeatOutgoing: 4000,
        onConnect: () => {
          this.connected = true;
          if (this.stompClient) {
            this.stompClient.subscribe('/topic/session', (message) => {
              const data: Message = JSON.parse(message.body);
              this.messageSubject.next(data);
            });
          }
          resolve();
        },
        onStompError: (frame) => {
          reject(new Error(frame.headers['message'] || 'STOMP error'));
        },
        onWebSocketError: (event) => {
          reject(event);
        }
      });

      this.stompClient.activate();
    });
  }

  disconnect() {
    if (this.stompClient && this.connected) {
      this.stompClient.deactivate();
      this.connected = false;
    }
  }

  joinSession(userName: string) {
    if (this.stompClient && this.connected && this.stompClient.connected) {
      this.stompClient.publish({
        destination: '/app/join',
        body: JSON.stringify({
          type: 'JOIN',
          userName: userName
        })
      });
    }
  }

  selectNumber(sessionId: string, userId: string, userName: string, number: number) {
    if (this.stompClient && this.connected && this.stompClient.connected) {
      this.stompClient.publish({
        destination: '/app/select',
        body: JSON.stringify({
          type: 'SELECT',
          sessionId: sessionId,
          userId: userId,
          userName: userName,
          selectedNumber: number
        })
      });
    }
  }

  flipVotes(sessionId: string) {
    if (this.stompClient && this.connected && this.stompClient.connected) {
      this.stompClient.publish({
        destination: '/app/flip',
        body: JSON.stringify({
          type: 'FLIP',
          sessionId: sessionId
        })
      });
    }
  }

  leaveSession(sessionId: string, userId: string) {
    if (this.stompClient && this.connected && this.stompClient.connected) {
      this.stompClient.publish({
        destination: '/app/leave',
        body: JSON.stringify({
          type: 'LEAVE',
          sessionId: sessionId,
          userId: userId
        })
      });
    }
  }

  isConnected(): boolean {
    return this.connected;
  }
}

