package com.campus2career.data.repository;

import com.campus2career.data.remote.GroqClient;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class AIRepository_Factory implements Factory<AIRepository> {
  private final Provider<GroqClient> groqClientProvider;

  public AIRepository_Factory(Provider<GroqClient> groqClientProvider) {
    this.groqClientProvider = groqClientProvider;
  }

  @Override
  public AIRepository get() {
    return newInstance(groqClientProvider.get());
  }

  public static AIRepository_Factory create(Provider<GroqClient> groqClientProvider) {
    return new AIRepository_Factory(groqClientProvider);
  }

  public static AIRepository newInstance(GroqClient groqClient) {
    return new AIRepository(groqClient);
  }
}
