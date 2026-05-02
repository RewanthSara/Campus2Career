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
public final class ApplicationRepository_Factory implements Factory<ApplicationRepository> {
  private final Provider<SupabaseClient> supabaseProvider;

  public ApplicationRepository_Factory(Provider<SupabaseClient> supabaseProvider) {
    this.supabaseProvider = supabaseProvider;
  }

  @Override
  public ApplicationRepository get() {
    return newInstance(supabaseProvider.get());
  }

  public static ApplicationRepository_Factory create(Provider<SupabaseClient> supabaseProvider) {
    return new ApplicationRepository_Factory(supabaseProvider);
  }

  public static ApplicationRepository newInstance(SupabaseClient supabase) {
    return new ApplicationRepository(supabase);
  }
}
