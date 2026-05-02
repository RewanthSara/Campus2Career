package com.campus2career.data.remote;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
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
public final class GroqClient_Factory implements Factory<GroqClient> {
  @Override
  public GroqClient get() {
    return newInstance();
  }

  public static GroqClient_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static GroqClient newInstance() {
    return new GroqClient();
  }

  private static final class InstanceHolder {
    private static final GroqClient_Factory INSTANCE = new GroqClient_Factory();
  }
}
