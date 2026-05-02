package com.campus2career.di;

import com.campus2career.data.remote.GroqClient;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.Preconditions;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class AppModule_ProvideGroqClientFactory implements Factory<GroqClient> {
  @Override
  public GroqClient get() {
    return provideGroqClient();
  }

  public static AppModule_ProvideGroqClientFactory create() {
    return InstanceHolder.INSTANCE;
  }

  public static GroqClient provideGroqClient() {
    return Preconditions.checkNotNullFromProvides(AppModule.INSTANCE.provideGroqClient());
  }

  private static final class InstanceHolder {
    private static final AppModule_ProvideGroqClientFactory INSTANCE = new AppModule_ProvideGroqClientFactory();
  }
}
