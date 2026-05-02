package com.campus2career.ui.viewmodel;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import io.github.jan.supabase.SupabaseClient;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class VideoCallViewModel_Factory implements Factory<VideoCallViewModel> {
  private final Provider<SupabaseClient> supabaseProvider;

  private final Provider<Context> appContextProvider;

  public VideoCallViewModel_Factory(Provider<SupabaseClient> supabaseProvider,
      Provider<Context> appContextProvider) {
    this.supabaseProvider = supabaseProvider;
    this.appContextProvider = appContextProvider;
  }

  @Override
  public VideoCallViewModel get() {
    return newInstance(supabaseProvider.get(), appContextProvider.get());
  }

  public static VideoCallViewModel_Factory create(Provider<SupabaseClient> supabaseProvider,
      Provider<Context> appContextProvider) {
    return new VideoCallViewModel_Factory(supabaseProvider, appContextProvider);
  }

  public static VideoCallViewModel newInstance(SupabaseClient supabase, Context appContext) {
    return new VideoCallViewModel(supabase, appContext);
  }
}
