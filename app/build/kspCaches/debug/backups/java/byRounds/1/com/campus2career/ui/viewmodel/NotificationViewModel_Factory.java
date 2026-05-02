package com.campus2career.ui.viewmodel;

import com.campus2career.data.repository.NotificationRepository;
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
public final class NotificationViewModel_Factory implements Factory<NotificationViewModel> {
  private final Provider<NotificationRepository> notificationRepositoryProvider;

  public NotificationViewModel_Factory(
      Provider<NotificationRepository> notificationRepositoryProvider) {
    this.notificationRepositoryProvider = notificationRepositoryProvider;
  }

  @Override
  public NotificationViewModel get() {
    return newInstance(notificationRepositoryProvider.get());
  }

  public static NotificationViewModel_Factory create(
      Provider<NotificationRepository> notificationRepositoryProvider) {
    return new NotificationViewModel_Factory(notificationRepositoryProvider);
  }

  public static NotificationViewModel newInstance(NotificationRepository notificationRepository) {
    return new NotificationViewModel(notificationRepository);
  }
}
