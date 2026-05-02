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
public final class LogbookRepository_Factory implements Factory<LogbookRepository> {
  private final Provider<SupabaseClient> supabaseProvider;

  public LogbookRepository_Factory(Provider<SupabaseClient> supabaseProvider) {
    this.supabaseProvider = supabaseProvider;
  }

  @Override
  public LogbookRepository get() {
    return newInstance(supabaseProvider.get());
  }

  public static LogbookRepository_Factory create(Provider<SupabaseClient> supabaseProvider) {
    return new LogbookRepository_Factory(supabaseProvider);
  }

  public static LogbookRepository newInstance(SupabaseClient supabase) {
    return new LogbookRepository(supabase);
  }
}
