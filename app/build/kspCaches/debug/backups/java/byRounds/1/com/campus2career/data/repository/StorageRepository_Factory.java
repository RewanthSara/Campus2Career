package com.campus2career.data.repository;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import io.github.jan.supabase.SupabaseClient;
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
public final class StorageRepository_Factory implements Factory<StorageRepository> {
  private final Provider<SupabaseClient> supabaseProvider;

  public StorageRepository_Factory(Provider<SupabaseClient> supabaseProvider) {
    this.supabaseProvider = supabaseProvider;
  }

  @Override
  public StorageRepository get() {
    return newInstance(supabaseProvider.get());
  }

  public static StorageRepository_Factory create(Provider<SupabaseClient> supabaseProvider) {
    return new StorageRepository_Factory(supabaseProvider);
  }

  public static StorageRepository newInstance(SupabaseClient supabase) {
    return new StorageRepository(supabase);
  }
}
