package com.campus2career.ui.viewmodel;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import io.github.jan.supabase.SupabaseClient;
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
public final class MentorViewModel_Factory implements Factory<MentorViewModel> {
  private final Provider<SupabaseClient> supabaseProvider;

  public MentorViewModel_Factory(Provider<SupabaseClient> supabaseProvider) {
    this.supabaseProvider = supabaseProvider;
  }

  @Override
  public MentorViewModel get() {
    return newInstance(supabaseProvider.get());
  }

  public static MentorViewModel_Factory create(Provider<SupabaseClient> supabaseProvider) {
    return new MentorViewModel_Factory(supabaseProvider);
  }

  public static MentorViewModel newInstance(SupabaseClient supabase) {
    return new MentorViewModel(supabase);
  }
}
