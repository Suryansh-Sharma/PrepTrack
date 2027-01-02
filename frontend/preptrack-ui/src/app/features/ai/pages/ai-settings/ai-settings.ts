import { DatePipe } from '@angular/common';
import { Component, DestroyRef, inject, OnInit, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { ToastService } from '../../../../core/services/toast.service';
import { ConfirmDialogComponent } from '../../../../shared/components/confirm-dialog/confirm-dialog.component';
import { ErrorAlertComponent } from '../../../../shared/components/error-alert/error-alert.component';
import { SpinnerComponent } from '../../../../shared/components/spinner/spinner.component';
import { AiConfigResponse } from '../../models/ai.model';
import { AiService } from '../../services/ai.service';

@Component({
  selector: 'pt-ai-settings',
  imports: [DatePipe, ReactiveFormsModule, SpinnerComponent, ErrorAlertComponent, ConfirmDialogComponent],
  templateUrl: './ai-settings.html',
  styleUrl: './ai-settings.css',
})
export class AiSettings implements OnInit {
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly aiService = inject(AiService);
  private readonly toastService = inject(ToastService);
  private readonly destroyRef = inject(DestroyRef);

  config = signal<AiConfigResponse | null>(null);
  isLoading = signal<boolean>(true);
  isSaving = signal<boolean>(false);
  isDeleting = signal<boolean>(false);
  showDeleteConfirm = signal<boolean>(false);
  error = signal<string | null>(null);
  saveError = signal<string | null>(null);

  configForm = this.fb.group({
    provider: ['gemini', [Validators.required, Validators.maxLength(50)]],
    baseUrl: [
      'https://generativelanguage.googleapis.com/v1beta/openai',
      [Validators.required, Validators.maxLength(255)],
    ],
    model: ['gemini-3.5-flash-lite', [Validators.required, Validators.maxLength(100)]],
    apiKey: ['', [Validators.required, Validators.maxLength(512)]],
  });

  ngOnInit(): void {
    this.loadConfig();
  }

  loadConfig(): void {
    this.isLoading.set(true);
    this.error.set(null);

    this.aiService
      .getAiConfig()
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.isLoading.set(false)),
      )
      .subscribe({
        next: (res) => {
          this.config.set(res);
          if (res.configured) {
            this.configForm.patchValue({
              provider: res.provider ?? 'gemini',
              baseUrl: res.baseUrl ?? '',
              model: res.model ?? '',
              apiKey: '',
            });
          }
        },
        error: () => this.error.set('Failed to load AI settings.'),
      });
  }

  applyPreset(preset: 'gemini' | 'openai'): void {
    if (preset === 'gemini') {
      this.configForm.patchValue({
        provider: 'gemini',
        baseUrl: 'https://generativelanguage.googleapis.com/v1beta/openai',
        model: 'gemini-3.5-flash-lite',
      });
    } else {
      this.configForm.patchValue({
        provider: 'openai',
        baseUrl: 'https://api.openai.com',
        model: 'gpt-4o-mini',
      });
    }
  }

  onSubmit(): void {
    if (this.configForm.invalid || this.isSaving()) {
      this.configForm.markAllAsTouched();
      return;
    }

    this.isSaving.set(true);
    this.saveError.set(null);

    this.aiService
      .upsertAiConfig(this.configForm.getRawValue())
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.isSaving.set(false)),
      )
      .subscribe({
        next: (res) => {
          this.config.set(res);
          this.configForm.controls.apiKey.reset('');
          this.toastService.success('AI configuration saved');
        },
        error: (err) => {
          this.saveError.set(err?.error?.message || 'Failed to save AI configuration.');
        },
      });
  }

  confirmDelete(): void {
    if (this.isDeleting()) {
      return;
    }

    this.isDeleting.set(true);
    this.aiService
      .deleteAiConfig()
      .pipe(
        takeUntilDestroyed(this.destroyRef),
        finalize(() => this.isDeleting.set(false)),
      )
      .subscribe({
        next: () => {
          this.showDeleteConfirm.set(false);
          this.config.set({
            configured: false,
            provider: null,
            baseUrl: null,
            model: null,
            keyHint: null,
            updatedAt: null,
          });
          this.configForm.controls.apiKey.reset('');
          this.toastService.success('AI key removed');
        },
        error: () => this.toastService.error('Failed to remove AI key'),
      });
  }
}
