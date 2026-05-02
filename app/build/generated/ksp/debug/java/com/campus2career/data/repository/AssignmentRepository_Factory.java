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
public final class AssignmentRepository_Factory implements Factory<AssignmentRepository> {
  private final Provider<SupabaseClient> supabaseProvider;

  public AssignmentRepository_Factory(Provider<SupabaseClient> supabaseProvider) {
    this.supabaseProvider = supabaseProvider;
  }

  @Override
  public AssignmentRepository get() {
    return newInstance(supabaseProvider.get());
  }

  public static AssignmentRepository_Factory create(Provider<SupabaseClient> supabaseProvider) {
    return new AssignmentRepository_Factory(supabaseProvider);
  }

  public static AssignmentRepository newInstance(SupabaseClient supabase) {
    return new AssignmentRepository(supabase);
  }
}
