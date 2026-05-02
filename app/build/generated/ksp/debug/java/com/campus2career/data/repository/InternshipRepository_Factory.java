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
public final class InternshipRepository_Factory implements Factory<InternshipRepository> {
  private final Provider<SupabaseClient> supabaseProvider;

  public InternshipRepository_Factory(Provider<SupabaseClient> supabaseProvider) {
    this.supabaseProvider = supabaseProvider;
  }

  @Override
  public InternshipRepository get() {
    return newInstance(supabaseProvider.get());
  }

  public static InternshipRepository_Factory create(Provider<SupabaseClient> supabaseProvider) {
    return new InternshipRepository_Factory(supabaseProvider);
  }

  public static InternshipRepository newInstance(SupabaseClient supabase) {
    return new InternshipRepository(supabase);
  }
}
