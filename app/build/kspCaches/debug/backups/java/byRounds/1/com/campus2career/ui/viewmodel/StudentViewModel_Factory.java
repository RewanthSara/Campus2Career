package com.campus2career.ui.viewmodel;

import com.campus2career.data.repository.ApplicationRepository;
import com.campus2career.data.repository.AssignmentRepository;
import com.campus2career.data.repository.InternshipRepository;
import com.campus2career.data.repository.LogbookRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation",
    "nullness:initialization.field.uninitialized"
})
public final class StudentViewModel_Factory implements Factory<StudentViewModel> {
  private final Provider<ApplicationRepository> applicationRepositoryProvider;

  private final Provider<InternshipRepository> internshipRepositoryProvider;

  private final Provider<AssignmentRepository> assignmentRepositoryProvider;

  private final Provider<LogbookRepository> logbookRepositoryProvider;

  public StudentViewModel_Factory(Provider<ApplicationRepository> applicationRepositoryProvider,
      Provider<InternshipRepository> internshipRepositoryProvider,
      Provider<AssignmentRepository> assignmentRepositoryProvider,
      Provider<LogbookRepository> logbookRepositoryProvider) {
    this.applicationRepositoryProvider = applicationRepositoryProvider;
    this.internshipRepositoryProvider = internshipRepositoryProvider;
    this.assignmentRepositoryProvider = assignmentRepositoryProvider;
    this.logbookRepositoryProvider = logbookRepositoryProvider;
  }

  @Override
  public StudentViewModel get() {
    return newInstance(applicationRepositoryProvider.get(), internshipRepositoryProvider.get(), assignmentRepositoryProvider.get(), logbookRepositoryProvider.get());
  }

  public static StudentViewModel_Factory create(
      Provider<ApplicationRepository> applicationRepositoryProvider,
      Provider<InternshipRepository> internshipRepositoryProvider,
      Provider<AssignmentRepository> assignmentRepositoryProvider,
      Provider<LogbookRepository> logbookRepositoryProvider) {
    return new StudentViewModel_Factory(applicationRepositoryProvider, internshipRepositoryProvider, assignmentRepositoryProvider, logbookRepositoryProvider);
  }

  public static StudentViewModel newInstance(ApplicationRepository applicationRepository,
      InternshipRepository internshipRepository, AssignmentRepository assignmentRepository,
      LogbookRepository logbookRepository) {
    return new StudentViewModel(applicationRepository, internshipRepository, assignmentRepository, logbookRepository);
  }
}
