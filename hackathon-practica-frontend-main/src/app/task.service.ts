import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface Task {
  id: number;
  title: string;
  description: string | null;
  active: boolean;
}

export interface TaskInput {
  title: string;
  description: string;
}

@Injectable({ providedIn: 'root' })
export class TaskService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/tasks';

  list(active: boolean) { return this.http.get<Task[]>(this.url, { params: { active } }); }
  create(input: TaskInput) { return this.http.post<Task>(this.url, input); }
  edit(id: number, input: TaskInput) { return this.http.put<Task>(`${this.url}/${id}`, input); }
  deactivate(id: number) { return this.http.patch<Task>(`${this.url}/${id}/deactivate`, {}); }
  restore(id: number) { return this.http.patch<Task>(`${this.url}/${id}/restore`, {}); }
  exportPdf() { return this.http.get(`${this.url}/export/pdf`, { responseType: 'blob' }); }
}
