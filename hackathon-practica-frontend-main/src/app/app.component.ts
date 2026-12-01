import { Component, OnInit, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { Task, TaskService } from './task.service';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.component.html',
})
export class AppComponent implements OnInit {
  private readonly api = inject(TaskService);
  tasks: Task[] = [];
  title = '';
  description = '';
  editingId: number | null = null;
  showActive = true;
  error = '';

  ngOnInit(): void { void this.load(); }

  async load(): Promise<void> {
    this.error = '';
    try {
      this.tasks = await firstValueFrom(this.api.list(this.showActive));
    } catch {
      this.error = 'No se pudo cargar la lista. Revisa el backend.';
    }
  }

  edit(task: Task): void {
    this.editingId = task.id;
    this.title = task.title;
    this.description = task.description ?? '';
  }

  clear(form: NgForm): void {
    this.editingId = null;
    form.resetForm({ title: '', description: '' });
  }

  async save(form: NgForm): Promise<void> {
    if (form.invalid || !this.title.trim()) {
      this.error = 'Escribe un título válido.';
      return;
    }
    this.error = '';
    try {
      const input = { title: this.title.trim(), description: this.description.trim() };
      if (this.editingId === null) await firstValueFrom(this.api.create(input));
      else await firstValueFrom(this.api.edit(this.editingId, input));
      this.clear(form);
      await this.load();
    } catch {
      this.error = 'No se pudo guardar. Revisa los datos y la conexión.';
    }
  }

  async changeState(task: Task): Promise<void> {
    this.error = '';
    try {
      await firstValueFrom(task.active ? this.api.deactivate(task.id) : this.api.restore(task.id));
      await this.load();
    } catch {
      this.error = 'No se pudo cambiar el estado.';
    }
  }

  async downloadPdf(): Promise<void> {
    this.error = '';
    try {
      const file = await firstValueFrom(this.api.exportPdf());
      const url = URL.createObjectURL(file);
      const link = document.createElement('a');
      link.href = url;
      link.download = 'tareas.pdf';
      link.click();
      URL.revokeObjectURL(url);
    } catch {
      this.error = 'No se pudo descargar el reporte PDF.';
    }
  }
}
