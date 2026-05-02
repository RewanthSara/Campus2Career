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
public final class ChatViewModel_Factory implements Factory<ChatViewModel> {
  private final Provider<SupabaseClient> supabaseProvider;

  public ChatViewModel_Factory(Provider<SupabaseClient> supabaseProvider) {
    this.supabaseProvider = supabaseProvider;
  }

  @Override
  public ChatViewModel get() {
    return newInstance(supabaseProvider.get());
  }

  public static ChatViewModel_Factory create(Provider<SupabaseClient> supabaseProvider) {
    return new ChatViewModel_Factory(supabaseProvider);
  }

  public static ChatViewModel newInstance(SupabaseClient supabase) {
    return new ChatViewModel(supabase);
  }
}
