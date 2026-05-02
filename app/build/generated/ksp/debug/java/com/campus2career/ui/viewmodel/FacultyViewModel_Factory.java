package com.campus2career.ui.viewmodel;

import com.campus2career.data.repository.AssignmentRepository;
import com.campus2career.data.repository.UserRepository;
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
public final class FacultyViewModel_Factory implements Factory<FacultyViewModel> {
  private final Provider<AssignmentRepository> assignmentRepositoryProvider;

  private final Provider<UserRepository> userRepositoryProvider;

  public FacultyViewModel_Factory(Provider<AssignmentRepository> assignmentRepositoryProvider,
      Provider<UserRepository> userRepositoryProvider) {
    this.assignmentRepositoryProvider = assignmentRepositoryProvider;
    this.userRepositoryProvider = userRepositoryProvider;
  }

  @Override
  public FacultyViewModel get() {
    return newInstance(assignmentRepositoryProvider.get(), userRepositoryProvider.get());
  }

  public static FacultyViewModel_Factory create(
      Provider<AssignmentRepository> assignmentRepositoryProvider,
      Provider<UserRepository> userRepositoryProvider) {
    return new FacultyViewModel_Factory(assignmentRepositoryProvider, userRepositoryProvider);
  }

  public static FacultyViewModel newInstance(AssignmentRepository assignmentRepository,
      UserRepository userRepository) {
    return new FacultyViewModel(assignmentRepository, userRepository);
  }
}
