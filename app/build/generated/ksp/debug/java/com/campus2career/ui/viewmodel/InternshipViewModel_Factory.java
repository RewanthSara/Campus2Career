package com.campus2career.ui.viewmodel;

import com.campus2career.data.repository.InternshipRepository;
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
public final class InternshipViewModel_Factory implements Factory<InternshipViewModel> {
  private final Provider<InternshipRepository> internshipRepositoryProvider;

  public InternshipViewModel_Factory(Provider<InternshipRepository> internshipRepositoryProvider) {
    this.internshipRepositoryProvider = internshipRepositoryProvider;
  }

  @Override
  public InternshipViewModel get() {
    return newInstance(internshipRepositoryProvider.get());
  }

  public static InternshipViewModel_Factory create(
      Provider<InternshipRepository> internshipRepositoryProvider) {
    return new InternshipViewModel_Factory(internshipRepositoryProvider);
  }

  public static InternshipViewModel newInstance(InternshipRepository internshipRepository) {
    return new InternshipViewModel(internshipRepository);
  }
}
