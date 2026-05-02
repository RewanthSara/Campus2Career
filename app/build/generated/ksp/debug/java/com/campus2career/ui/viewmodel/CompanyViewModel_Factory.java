package com.campus2career.ui.viewmodel;

import com.campus2career.data.repository.ApplicationRepository;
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
public final class CompanyViewModel_Factory implements Factory<CompanyViewModel> {
  private final Provider<InternshipRepository> internshipRepositoryProvider;

  private final Provider<ApplicationRepository> applicationRepositoryProvider;

  public CompanyViewModel_Factory(Provider<InternshipRepository> internshipRepositoryProvider,
      Provider<ApplicationRepository> applicationRepositoryProvider) {
    this.internshipRepositoryProvider = internshipRepositoryProvider;
    this.applicationRepositoryProvider = applicationRepositoryProvider;
  }

  @Override
  public CompanyViewModel get() {
    return newInstance(internshipRepositoryProvider.get(), applicationRepositoryProvider.get());
  }

  public static CompanyViewModel_Factory create(
      Provider<InternshipRepository> internshipRepositoryProvider,
      Provider<ApplicationRepository> applicationRepositoryProvider) {
    return new CompanyViewModel_Factory(internshipRepositoryProvider, applicationRepositoryProvider);
  }

  public static CompanyViewModel newInstance(InternshipRepository internshipRepository,
      ApplicationRepository applicationRepository) {
    return new CompanyViewModel(internshipRepository, applicationRepository);
  }
}
