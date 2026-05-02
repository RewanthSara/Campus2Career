package com.campus2career.ui.viewmodel;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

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
public final class NewsViewModel_Factory implements Factory<NewsViewModel> {
  @Override
  public NewsViewModel get() {
    return newInstance();
  }

  public static NewsViewModel_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static NewsViewModel newInstance() {
    return new NewsViewModel();
  }

  private static final class InstanceHolder {
    private static final NewsViewModel_Factory INSTANCE = new NewsViewModel_Factory();
  }
}
