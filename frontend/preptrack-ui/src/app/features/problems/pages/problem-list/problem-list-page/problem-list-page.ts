import { Component, OnInit, signal, Signal } from '@angular/core';
import { ProblemService } from '../../../services/problem.service';
import { DIFFICULTY, ProblemResponse, ProblemFilter, CreateOrUpdateProblem } from '../../../models/problem-model';
import { PageResponse } from '../../../../../shared/models/commonTypes';
import { SpinnerComponent } from '../../../../../shared/components/spinner/spinner.component';
import { LoginResponse } from '../../../../auth/models/login.modals';
import { DatePipe, TitleCasePipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../../auth/services/auth.service';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ToastService } from '../../../../../core/services/toast.service';
import { LogAttemptModal } from '../../../../attempts/components/log-attempt-modal/log-attempt-modal';
import { UserProblemService } from '../../../services/user-problem.service';
import { ErrorAlertComponent } from '../../../../../shared/components/error-alert/error-alert.component';

@Component({
  selector: 'pt-problem-list-page',
  imports: [SpinnerComponent, DatePipe, TitleCasePipe, ReactiveFormsModule, LogAttemptModal, RouterLink, ErrorAlertComponent],
  templateUrl: './problem-list-page.html',
  styleUrl: './problem-list-page.css',
})
export class ProblemListPage implements OnInit {
  problemResponsePage = signal<PageResponse<ProblemResponse> | null>(null);

  isLoading = signal<boolean>(true);
  error = signal<string | null>(null);
  isAddModalOpen = signal(false);
  isSubmitting = signal(false);
  editingProblemId = signal<number | null>(null);
  addProblemError = signal<string | null>(null);
  selectedProblemForAttempt = signal<{ id: number; title: string } | null>(null);
  savingProblemId = signal<number | null>(null);
  savedProblemIds = signal<Set<number>>(new Set());

  difficulties = Object.values(DIFFICULTY);

  addProblemForm: FormGroup;

  // Default filters
  currentFilter: ProblemFilter = {
    page: 0,
    size: 10,
    sortBy: 'createdAt',
    sortDirection: 'DESC',
  };

  // Expose the currentUser signal directly from AuthService
  currentUser: Signal<LoginResponse | null>;

  constructor(
    private problemService: ProblemService,
    private authService: AuthService,
    private fb: FormBuilder,
    private toastService: ToastService,
    private userProblemService: UserProblemService
  ) {
    this.currentUser = this.authService.currentUser;
    this.addProblemForm = this.fb.group({
      title: ['', [Validators.required, Validators.maxLength(255)]],
      topic: ['', [Validators.required, Validators.maxLength(100)]],
      difficulty: [DIFFICULTY.EASY, [Validators.required]],
      externalLink: ['', [Validators.required, Validators.maxLength(512)]],
      source: ['', [Validators.maxLength(50)]],
      externalProblemId: ['', [Validators.maxLength(100)]],
    });
  }

  ngOnInit(): void {
    this.loadProblems();
  }

  loadProblems(): void {
    this.isLoading.set(true);
    this.error.set(null);

    this.problemService.getProblems(this.currentFilter).subscribe({
      next: (response) => {
        this.problemResponsePage.set(response);
        this.isLoading.set(false);
      },
      error: (error) => {
        console.error('Failed to load problems:', error);
        this.error.set('Failed to load problems. Please try again later.');
        this.isLoading.set(false);
      },
    });
  }

  onPageChange(newPage: number): void {
    if (newPage < 0 || newPage >= (this.problemResponsePage()?.totalPages || 0)) {
      return;
    }
    this.currentFilter.page = newPage;
    this.loadProblems();
  }

  getDifficultyClass(difficulty: string): string {
    switch (difficulty.toUpperCase()) {
      case 'EASY':
        return 'easy';
      case 'MEDIUM':
        return 'medium';
      case 'HARD':
        return 'hard';
      default:
        return 'easy';
    }
  }

  toggleSort(column: string): void {
    if (this.currentFilter.sortBy === column) {
      this.currentFilter.sortDirection =
        this.currentFilter.sortDirection === 'ASC' ? 'DESC' : 'ASC';
    } else {
      this.currentFilter.sortBy = column;
      this.currentFilter.sortDirection = 'ASC';
    }
    this.currentFilter.page = 0;
    this.loadProblems();
  }

  openAddModal(): void {
    this.editingProblemId.set(null);
    this.addProblemForm.reset({
      title: '',
      topic: '',
      difficulty: DIFFICULTY.EASY,
      externalLink: '',
      source: '',
      externalProblemId: '',
    });
    this.addProblemError.set(null);
    this.isAddModalOpen.set(true);
  }

  openEditModal(problem: ProblemResponse): void {
    this.editingProblemId.set(problem.id);
    this.addProblemForm.reset({
      title: problem.title,
      topic: problem.topic,
      difficulty: problem.difficulty,
      externalLink: problem.externalLink,
      source: problem.source ?? '',
      externalProblemId: problem.externalProblemId ?? '',
    });
    this.addProblemError.set(null);
    this.isAddModalOpen.set(true);
  }

  closeAddModal(): void {
    this.isAddModalOpen.set(false);
    this.editingProblemId.set(null);
    this.addProblemError.set(null);
  }

  onAddProblemSubmit(): void {
    if (this.addProblemForm.invalid) {
      this.addProblemForm.markAllAsTouched();
      return;
    }

    this.isSubmitting.set(true);
    this.addProblemError.set(null);

    const formValue = this.addProblemForm.getRawValue() as CreateOrUpdateProblem;
    const editingId = this.editingProblemId();
    const request$ =
      editingId !== null
        ? this.problemService.updateProblem(editingId, formValue)
        : this.problemService.createProblem(formValue);

    request$.subscribe({
      next: () => {
        this.isSubmitting.set(false);
        this.toastService.success(
          editingId !== null ? 'Problem updated successfully!' : 'Problem added successfully!'
        );
        this.closeAddModal();
        this.loadProblems();
      },
      error: (err) => {
        console.error('Failed to save problem:', err);
        this.isSubmitting.set(false);
        this.addProblemError.set(
          err?.error?.message || err?.error || 'Failed to save problem. Please try again.'
        );
      },
    });
  }

  openAttemptModal(id: number, title: string): void {
    this.selectedProblemForAttempt.set({ id, title });
  }

  closeAttemptModal(): void {
    this.selectedProblemForAttempt.set(null);
  }

  onAttemptSaved(): void {
    this.closeAttemptModal();
  }

  saveToMyProblems(problemId: number): void {
    if (this.savingProblemId() !== null || this.savedProblemIds().has(problemId)) {
      return;
    }

    this.savingProblemId.set(problemId);
    this.userProblemService.addToUser({ problemId }).subscribe({
      next: () => {
        this.savingProblemId.set(null);
        this.savedProblemIds.update((set) => new Set(set).add(problemId));
        this.toastService.success('Saved to My Problems');
      },
      error: (err) => {
        this.savingProblemId.set(null);
        const msg = err?.error?.message || err?.error || 'Could not save problem';
        this.toastService.error(typeof msg === 'string' ? msg : 'Could not save problem');
      },
    });
  }
}
