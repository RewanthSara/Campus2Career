package com.campus2career;

import android.app.Activity;
import android.app.Service;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;
import com.campus2career.data.remote.GroqClient;
import com.campus2career.data.repository.AIRepository;
import com.campus2career.data.repository.ApplicationRepository;
import com.campus2career.data.repository.AssignmentRepository;
import com.campus2career.data.repository.AuthRepository;
import com.campus2career.data.repository.InternshipRepository;
import com.campus2career.data.repository.LogbookRepository;
import com.campus2career.data.repository.NotificationRepository;
import com.campus2career.data.repository.UserRepository;
import com.campus2career.di.AppModule_ProvideFirebaseAuthFactory;
import com.campus2career.di.AppModule_ProvideGroqClientFactory;
import com.campus2career.di.AppModule_ProvideSupabaseClientFactory;
import com.campus2career.ui.viewmodel.AIViewModel;
import com.campus2career.ui.viewmodel.AIViewModel_HiltModules;
import com.campus2career.ui.viewmodel.AIViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.campus2career.ui.viewmodel.AIViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.campus2career.ui.viewmodel.AuthViewModel;
import com.campus2career.ui.viewmodel.AuthViewModel_HiltModules;
import com.campus2career.ui.viewmodel.AuthViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.campus2career.ui.viewmodel.AuthViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.campus2career.ui.viewmodel.ChatViewModel;
import com.campus2career.ui.viewmodel.ChatViewModel_HiltModules;
import com.campus2career.ui.viewmodel.ChatViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.campus2career.ui.viewmodel.ChatViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.campus2career.ui.viewmodel.CompanyViewModel;
import com.campus2career.ui.viewmodel.CompanyViewModel_HiltModules;
import com.campus2career.ui.viewmodel.CompanyViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.campus2career.ui.viewmodel.CompanyViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.campus2career.ui.viewmodel.FacultyViewModel;
import com.campus2career.ui.viewmodel.FacultyViewModel_HiltModules;
import com.campus2career.ui.viewmodel.FacultyViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.campus2career.ui.viewmodel.FacultyViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.campus2career.ui.viewmodel.InternshipViewModel;
import com.campus2career.ui.viewmodel.InternshipViewModel_HiltModules;
import com.campus2career.ui.viewmodel.InternshipViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.campus2career.ui.viewmodel.InternshipViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.campus2career.ui.viewmodel.MentorViewModel;
import com.campus2career.ui.viewmodel.MentorViewModel_HiltModules;
import com.campus2career.ui.viewmodel.MentorViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.campus2career.ui.viewmodel.MentorViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.campus2career.ui.viewmodel.NewsViewModel;
import com.campus2career.ui.viewmodel.NewsViewModel_HiltModules;
import com.campus2career.ui.viewmodel.NewsViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.campus2career.ui.viewmodel.NewsViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.campus2career.ui.viewmodel.NotificationViewModel;
import com.campus2career.ui.viewmodel.NotificationViewModel_HiltModules;
import com.campus2career.ui.viewmodel.NotificationViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.campus2career.ui.viewmodel.NotificationViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.campus2career.ui.viewmodel.StudentViewModel;
import com.campus2career.ui.viewmodel.StudentViewModel_HiltModules;
import com.campus2career.ui.viewmodel.StudentViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.campus2career.ui.viewmodel.StudentViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.campus2career.ui.viewmodel.VideoCallViewModel;
import com.campus2career.ui.viewmodel.VideoCallViewModel_HiltModules;
import com.campus2career.ui.viewmodel.VideoCallViewModel_HiltModules_BindsModule_Binds_LazyMapKey;
import com.campus2career.ui.viewmodel.VideoCallViewModel_HiltModules_KeyModule_Provide_LazyMapKey;
import com.google.firebase.auth.FirebaseAuth;
import dagger.hilt.android.ActivityRetainedLifecycle;
import dagger.hilt.android.ViewModelLifecycle;
import dagger.hilt.android.internal.builders.ActivityComponentBuilder;
import dagger.hilt.android.internal.builders.ActivityRetainedComponentBuilder;
import dagger.hilt.android.internal.builders.FragmentComponentBuilder;
import dagger.hilt.android.internal.builders.ServiceComponentBuilder;
import dagger.hilt.android.internal.builders.ViewComponentBuilder;
import dagger.hilt.android.internal.builders.ViewModelComponentBuilder;
import dagger.hilt.android.internal.builders.ViewWithFragmentComponentBuilder;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories;
import dagger.hilt.android.internal.lifecycle.DefaultViewModelFactories_InternalFactoryFactory_Factory;
import dagger.hilt.android.internal.managers.ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory;
import dagger.hilt.android.internal.managers.SavedStateHandleHolder;
import dagger.hilt.android.internal.modules.ApplicationContextModule;
import dagger.hilt.android.internal.modules.ApplicationContextModule_ProvideContextFactory;
import dagger.internal.DaggerGenerated;
import dagger.internal.DoubleCheck;
import dagger.internal.LazyClassKeyMap;
import dagger.internal.MapBuilder;
import dagger.internal.Preconditions;
import dagger.internal.Provider;
import io.github.jan.supabase.SupabaseClient;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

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
public final class DaggerCampus2CareerApp_HiltComponents_SingletonC {
  private DaggerCampus2CareerApp_HiltComponents_SingletonC() {
  }

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private ApplicationContextModule applicationContextModule;

    private Builder() {
    }

    public Builder applicationContextModule(ApplicationContextModule applicationContextModule) {
      this.applicationContextModule = Preconditions.checkNotNull(applicationContextModule);
      return this;
    }

    public Campus2CareerApp_HiltComponents.SingletonC build() {
      Preconditions.checkBuilderRequirement(applicationContextModule, ApplicationContextModule.class);
      return new SingletonCImpl(applicationContextModule);
    }
  }

  private static final class ActivityRetainedCBuilder implements Campus2CareerApp_HiltComponents.ActivityRetainedC.Builder {
    private final SingletonCImpl singletonCImpl;

    private SavedStateHandleHolder savedStateHandleHolder;

    private ActivityRetainedCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ActivityRetainedCBuilder savedStateHandleHolder(
        SavedStateHandleHolder savedStateHandleHolder) {
      this.savedStateHandleHolder = Preconditions.checkNotNull(savedStateHandleHolder);
      return this;
    }

    @Override
    public Campus2CareerApp_HiltComponents.ActivityRetainedC build() {
      Preconditions.checkBuilderRequirement(savedStateHandleHolder, SavedStateHandleHolder.class);
      return new ActivityRetainedCImpl(singletonCImpl, savedStateHandleHolder);
    }
  }

  private static final class ActivityCBuilder implements Campus2CareerApp_HiltComponents.ActivityC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private Activity activity;

    private ActivityCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ActivityCBuilder activity(Activity activity) {
      this.activity = Preconditions.checkNotNull(activity);
      return this;
    }

    @Override
    public Campus2CareerApp_HiltComponents.ActivityC build() {
      Preconditions.checkBuilderRequirement(activity, Activity.class);
      return new ActivityCImpl(singletonCImpl, activityRetainedCImpl, activity);
    }
  }

  private static final class FragmentCBuilder implements Campus2CareerApp_HiltComponents.FragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private Fragment fragment;

    private FragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public FragmentCBuilder fragment(Fragment fragment) {
      this.fragment = Preconditions.checkNotNull(fragment);
      return this;
    }

    @Override
    public Campus2CareerApp_HiltComponents.FragmentC build() {
      Preconditions.checkBuilderRequirement(fragment, Fragment.class);
      return new FragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragment);
    }
  }

  private static final class ViewWithFragmentCBuilder implements Campus2CareerApp_HiltComponents.ViewWithFragmentC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private View view;

    private ViewWithFragmentCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;
    }

    @Override
    public ViewWithFragmentCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public Campus2CareerApp_HiltComponents.ViewWithFragmentC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewWithFragmentCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl, view);
    }
  }

  private static final class ViewCBuilder implements Campus2CareerApp_HiltComponents.ViewC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private View view;

    private ViewCBuilder(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
    }

    @Override
    public ViewCBuilder view(View view) {
      this.view = Preconditions.checkNotNull(view);
      return this;
    }

    @Override
    public Campus2CareerApp_HiltComponents.ViewC build() {
      Preconditions.checkBuilderRequirement(view, View.class);
      return new ViewCImpl(singletonCImpl, activityRetainedCImpl, activityCImpl, view);
    }
  }

  private static final class ViewModelCBuilder implements Campus2CareerApp_HiltComponents.ViewModelC.Builder {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private SavedStateHandle savedStateHandle;

    private ViewModelLifecycle viewModelLifecycle;

    private ViewModelCBuilder(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
    }

    @Override
    public ViewModelCBuilder savedStateHandle(SavedStateHandle handle) {
      this.savedStateHandle = Preconditions.checkNotNull(handle);
      return this;
    }

    @Override
    public ViewModelCBuilder viewModelLifecycle(ViewModelLifecycle viewModelLifecycle) {
      this.viewModelLifecycle = Preconditions.checkNotNull(viewModelLifecycle);
      return this;
    }

    @Override
    public Campus2CareerApp_HiltComponents.ViewModelC build() {
      Preconditions.checkBuilderRequirement(savedStateHandle, SavedStateHandle.class);
      Preconditions.checkBuilderRequirement(viewModelLifecycle, ViewModelLifecycle.class);
      return new ViewModelCImpl(singletonCImpl, activityRetainedCImpl, savedStateHandle, viewModelLifecycle);
    }
  }

  private static final class ServiceCBuilder implements Campus2CareerApp_HiltComponents.ServiceC.Builder {
    private final SingletonCImpl singletonCImpl;

    private Service service;

    private ServiceCBuilder(SingletonCImpl singletonCImpl) {
      this.singletonCImpl = singletonCImpl;
    }

    @Override
    public ServiceCBuilder service(Service service) {
      this.service = Preconditions.checkNotNull(service);
      return this;
    }

    @Override
    public Campus2CareerApp_HiltComponents.ServiceC build() {
      Preconditions.checkBuilderRequirement(service, Service.class);
      return new ServiceCImpl(singletonCImpl, service);
    }
  }

  private static final class ViewWithFragmentCImpl extends Campus2CareerApp_HiltComponents.ViewWithFragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl;

    private final ViewWithFragmentCImpl viewWithFragmentCImpl = this;

    private ViewWithFragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        FragmentCImpl fragmentCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;
      this.fragmentCImpl = fragmentCImpl;


    }
  }

  private static final class FragmentCImpl extends Campus2CareerApp_HiltComponents.FragmentC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final FragmentCImpl fragmentCImpl = this;

    private FragmentCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, ActivityCImpl activityCImpl,
        Fragment fragmentParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return activityCImpl.getHiltInternalFactoryFactory();
    }

    @Override
    public ViewWithFragmentComponentBuilder viewWithFragmentComponentBuilder() {
      return new ViewWithFragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl, fragmentCImpl);
    }
  }

  private static final class ViewCImpl extends Campus2CareerApp_HiltComponents.ViewC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl;

    private final ViewCImpl viewCImpl = this;

    private ViewCImpl(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
        ActivityCImpl activityCImpl, View viewParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;
      this.activityCImpl = activityCImpl;


    }
  }

  private static final class ActivityCImpl extends Campus2CareerApp_HiltComponents.ActivityC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ActivityCImpl activityCImpl = this;

    private ActivityCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, Activity activityParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;


    }

    @Override
    public void injectMainActivity(MainActivity arg0) {
    }

    @Override
    public DefaultViewModelFactories.InternalFactoryFactory getHiltInternalFactoryFactory() {
      return DefaultViewModelFactories_InternalFactoryFactory_Factory.newInstance(getViewModelKeys(), new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl));
    }

    @Override
    public Map<Class<?>, Boolean> getViewModelKeys() {
      return LazyClassKeyMap.<Boolean>of(MapBuilder.<String, Boolean>newMapBuilder(11).put(AIViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, AIViewModel_HiltModules.KeyModule.provide()).put(AuthViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, AuthViewModel_HiltModules.KeyModule.provide()).put(ChatViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, ChatViewModel_HiltModules.KeyModule.provide()).put(CompanyViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, CompanyViewModel_HiltModules.KeyModule.provide()).put(FacultyViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, FacultyViewModel_HiltModules.KeyModule.provide()).put(InternshipViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, InternshipViewModel_HiltModules.KeyModule.provide()).put(MentorViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, MentorViewModel_HiltModules.KeyModule.provide()).put(NewsViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, NewsViewModel_HiltModules.KeyModule.provide()).put(NotificationViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, NotificationViewModel_HiltModules.KeyModule.provide()).put(StudentViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, StudentViewModel_HiltModules.KeyModule.provide()).put(VideoCallViewModel_HiltModules_KeyModule_Provide_LazyMapKey.lazyClassKeyName, VideoCallViewModel_HiltModules.KeyModule.provide()).build());
    }

    @Override
    public ViewModelComponentBuilder getViewModelComponentBuilder() {
      return new ViewModelCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public FragmentComponentBuilder fragmentComponentBuilder() {
      return new FragmentCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }

    @Override
    public ViewComponentBuilder viewComponentBuilder() {
      return new ViewCBuilder(singletonCImpl, activityRetainedCImpl, activityCImpl);
    }
  }

  private static final class ViewModelCImpl extends Campus2CareerApp_HiltComponents.ViewModelC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl;

    private final ViewModelCImpl viewModelCImpl = this;

    private Provider<AIViewModel> aIViewModelProvider;

    private Provider<AuthViewModel> authViewModelProvider;

    private Provider<ChatViewModel> chatViewModelProvider;

    private Provider<CompanyViewModel> companyViewModelProvider;

    private Provider<FacultyViewModel> facultyViewModelProvider;

    private Provider<InternshipViewModel> internshipViewModelProvider;

    private Provider<MentorViewModel> mentorViewModelProvider;

    private Provider<NewsViewModel> newsViewModelProvider;

    private Provider<NotificationViewModel> notificationViewModelProvider;

    private Provider<StudentViewModel> studentViewModelProvider;

    private Provider<VideoCallViewModel> videoCallViewModelProvider;

    private ViewModelCImpl(SingletonCImpl singletonCImpl,
        ActivityRetainedCImpl activityRetainedCImpl, SavedStateHandle savedStateHandleParam,
        ViewModelLifecycle viewModelLifecycleParam) {
      this.singletonCImpl = singletonCImpl;
      this.activityRetainedCImpl = activityRetainedCImpl;

      initialize(savedStateHandleParam, viewModelLifecycleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandle savedStateHandleParam,
        final ViewModelLifecycle viewModelLifecycleParam) {
      this.aIViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 0);
      this.authViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 1);
      this.chatViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 2);
      this.companyViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 3);
      this.facultyViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 4);
      this.internshipViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 5);
      this.mentorViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 6);
      this.newsViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 7);
      this.notificationViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 8);
      this.studentViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 9);
      this.videoCallViewModelProvider = new SwitchingProvider<>(singletonCImpl, activityRetainedCImpl, viewModelCImpl, 10);
    }

    @Override
    public Map<Class<?>, javax.inject.Provider<ViewModel>> getHiltViewModelMap() {
      return LazyClassKeyMap.<javax.inject.Provider<ViewModel>>of(MapBuilder.<String, javax.inject.Provider<ViewModel>>newMapBuilder(11).put(AIViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) aIViewModelProvider)).put(AuthViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) authViewModelProvider)).put(ChatViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) chatViewModelProvider)).put(CompanyViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) companyViewModelProvider)).put(FacultyViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) facultyViewModelProvider)).put(InternshipViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) internshipViewModelProvider)).put(MentorViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) mentorViewModelProvider)).put(NewsViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) newsViewModelProvider)).put(NotificationViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) notificationViewModelProvider)).put(StudentViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) studentViewModelProvider)).put(VideoCallViewModel_HiltModules_BindsModule_Binds_LazyMapKey.lazyClassKeyName, ((Provider) videoCallViewModelProvider)).build());
    }

    @Override
    public Map<Class<?>, Object> getHiltViewModelAssistedMap() {
      return Collections.<Class<?>, Object>emptyMap();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final ViewModelCImpl viewModelCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          ViewModelCImpl viewModelCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.viewModelCImpl = viewModelCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.campus2career.ui.viewmodel.AIViewModel 
          return (T) new AIViewModel(singletonCImpl.aIRepositoryProvider.get());

          case 1: // com.campus2career.ui.viewmodel.AuthViewModel 
          return (T) new AuthViewModel(singletonCImpl.authRepositoryProvider.get(), singletonCImpl.userRepositoryProvider.get());

          case 2: // com.campus2career.ui.viewmodel.ChatViewModel 
          return (T) new ChatViewModel(singletonCImpl.provideSupabaseClientProvider.get());

          case 3: // com.campus2career.ui.viewmodel.CompanyViewModel 
          return (T) new CompanyViewModel(singletonCImpl.internshipRepositoryProvider.get(), singletonCImpl.applicationRepositoryProvider.get());

          case 4: // com.campus2career.ui.viewmodel.FacultyViewModel 
          return (T) new FacultyViewModel(singletonCImpl.assignmentRepositoryProvider.get(), singletonCImpl.userRepositoryProvider.get());

          case 5: // com.campus2career.ui.viewmodel.InternshipViewModel 
          return (T) new InternshipViewModel(singletonCImpl.internshipRepositoryProvider.get());

          case 6: // com.campus2career.ui.viewmodel.MentorViewModel 
          return (T) new MentorViewModel(singletonCImpl.provideSupabaseClientProvider.get());

          case 7: // com.campus2career.ui.viewmodel.NewsViewModel 
          return (T) new NewsViewModel();

          case 8: // com.campus2career.ui.viewmodel.NotificationViewModel 
          return (T) new NotificationViewModel(singletonCImpl.notificationRepositoryProvider.get());

          case 9: // com.campus2career.ui.viewmodel.StudentViewModel 
          return (T) new StudentViewModel(singletonCImpl.applicationRepositoryProvider.get(), singletonCImpl.internshipRepositoryProvider.get(), singletonCImpl.assignmentRepositoryProvider.get(), singletonCImpl.logbookRepositoryProvider.get());

          case 10: // com.campus2career.ui.viewmodel.VideoCallViewModel 
          return (T) new VideoCallViewModel(singletonCImpl.provideSupabaseClientProvider.get(), ApplicationContextModule_ProvideContextFactory.provideContext(singletonCImpl.applicationContextModule));

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ActivityRetainedCImpl extends Campus2CareerApp_HiltComponents.ActivityRetainedC {
    private final SingletonCImpl singletonCImpl;

    private final ActivityRetainedCImpl activityRetainedCImpl = this;

    private Provider<ActivityRetainedLifecycle> provideActivityRetainedLifecycleProvider;

    private ActivityRetainedCImpl(SingletonCImpl singletonCImpl,
        SavedStateHandleHolder savedStateHandleHolderParam) {
      this.singletonCImpl = singletonCImpl;

      initialize(savedStateHandleHolderParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final SavedStateHandleHolder savedStateHandleHolderParam) {
      this.provideActivityRetainedLifecycleProvider = DoubleCheck.provider(new SwitchingProvider<ActivityRetainedLifecycle>(singletonCImpl, activityRetainedCImpl, 0));
    }

    @Override
    public ActivityComponentBuilder activityComponentBuilder() {
      return new ActivityCBuilder(singletonCImpl, activityRetainedCImpl);
    }

    @Override
    public ActivityRetainedLifecycle getActivityRetainedLifecycle() {
      return provideActivityRetainedLifecycleProvider.get();
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final ActivityRetainedCImpl activityRetainedCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, ActivityRetainedCImpl activityRetainedCImpl,
          int id) {
        this.singletonCImpl = singletonCImpl;
        this.activityRetainedCImpl = activityRetainedCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // dagger.hilt.android.ActivityRetainedLifecycle 
          return (T) ActivityRetainedComponentManager_LifecycleModule_ProvideActivityRetainedLifecycleFactory.provideActivityRetainedLifecycle();

          default: throw new AssertionError(id);
        }
      }
    }
  }

  private static final class ServiceCImpl extends Campus2CareerApp_HiltComponents.ServiceC {
    private final SingletonCImpl singletonCImpl;

    private final ServiceCImpl serviceCImpl = this;

    private ServiceCImpl(SingletonCImpl singletonCImpl, Service serviceParam) {
      this.singletonCImpl = singletonCImpl;


    }
  }

  private static final class SingletonCImpl extends Campus2CareerApp_HiltComponents.SingletonC {
    private final ApplicationContextModule applicationContextModule;

    private final SingletonCImpl singletonCImpl = this;

    private Provider<GroqClient> provideGroqClientProvider;

    private Provider<AIRepository> aIRepositoryProvider;

    private Provider<FirebaseAuth> provideFirebaseAuthProvider;

    private Provider<SupabaseClient> provideSupabaseClientProvider;

    private Provider<AuthRepository> authRepositoryProvider;

    private Provider<UserRepository> userRepositoryProvider;

    private Provider<InternshipRepository> internshipRepositoryProvider;

    private Provider<ApplicationRepository> applicationRepositoryProvider;

    private Provider<AssignmentRepository> assignmentRepositoryProvider;

    private Provider<NotificationRepository> notificationRepositoryProvider;

    private Provider<LogbookRepository> logbookRepositoryProvider;

    private SingletonCImpl(ApplicationContextModule applicationContextModuleParam) {
      this.applicationContextModule = applicationContextModuleParam;
      initialize(applicationContextModuleParam);

    }

    @SuppressWarnings("unchecked")
    private void initialize(final ApplicationContextModule applicationContextModuleParam) {
      this.provideGroqClientProvider = DoubleCheck.provider(new SwitchingProvider<GroqClient>(singletonCImpl, 1));
      this.aIRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<AIRepository>(singletonCImpl, 0));
      this.provideFirebaseAuthProvider = DoubleCheck.provider(new SwitchingProvider<FirebaseAuth>(singletonCImpl, 3));
      this.provideSupabaseClientProvider = DoubleCheck.provider(new SwitchingProvider<SupabaseClient>(singletonCImpl, 4));
      this.authRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<AuthRepository>(singletonCImpl, 2));
      this.userRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<UserRepository>(singletonCImpl, 5));
      this.internshipRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<InternshipRepository>(singletonCImpl, 6));
      this.applicationRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<ApplicationRepository>(singletonCImpl, 7));
      this.assignmentRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<AssignmentRepository>(singletonCImpl, 8));
      this.notificationRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<NotificationRepository>(singletonCImpl, 9));
      this.logbookRepositoryProvider = DoubleCheck.provider(new SwitchingProvider<LogbookRepository>(singletonCImpl, 10));
    }

    @Override
    public void injectCampus2CareerApp(Campus2CareerApp arg0) {
    }

    @Override
    public Set<Boolean> getDisableFragmentGetContextFix() {
      return Collections.<Boolean>emptySet();
    }

    @Override
    public ActivityRetainedComponentBuilder retainedComponentBuilder() {
      return new ActivityRetainedCBuilder(singletonCImpl);
    }

    @Override
    public ServiceComponentBuilder serviceComponentBuilder() {
      return new ServiceCBuilder(singletonCImpl);
    }

    private static final class SwitchingProvider<T> implements Provider<T> {
      private final SingletonCImpl singletonCImpl;

      private final int id;

      SwitchingProvider(SingletonCImpl singletonCImpl, int id) {
        this.singletonCImpl = singletonCImpl;
        this.id = id;
      }

      @SuppressWarnings("unchecked")
      @Override
      public T get() {
        switch (id) {
          case 0: // com.campus2career.data.repository.AIRepository 
          return (T) new AIRepository(singletonCImpl.provideGroqClientProvider.get());

          case 1: // com.campus2career.data.remote.GroqClient 
          return (T) AppModule_ProvideGroqClientFactory.provideGroqClient();

          case 2: // com.campus2career.data.repository.AuthRepository 
          return (T) new AuthRepository(singletonCImpl.provideFirebaseAuthProvider.get(), singletonCImpl.provideSupabaseClientProvider.get());

          case 3: // com.google.firebase.auth.FirebaseAuth 
          return (T) AppModule_ProvideFirebaseAuthFactory.provideFirebaseAuth();

          case 4: // io.github.jan.supabase.SupabaseClient 
          return (T) AppModule_ProvideSupabaseClientFactory.provideSupabaseClient();

          case 5: // com.campus2career.data.repository.UserRepository 
          return (T) new UserRepository(singletonCImpl.provideSupabaseClientProvider.get());

          case 6: // com.campus2career.data.repository.InternshipRepository 
          return (T) new InternshipRepository(singletonCImpl.provideSupabaseClientProvider.get());

          case 7: // com.campus2career.data.repository.ApplicationRepository 
          return (T) new ApplicationRepository(singletonCImpl.provideSupabaseClientProvider.get());

          case 8: // com.campus2career.data.repository.AssignmentRepository 
          return (T) new AssignmentRepository(singletonCImpl.provideSupabaseClientProvider.get());

          case 9: // com.campus2career.data.repository.NotificationRepository 
          return (T) new NotificationRepository(singletonCImpl.provideSupabaseClientProvider.get());

          case 10: // com.campus2career.data.repository.LogbookRepository 
          return (T) new LogbookRepository(singletonCImpl.provideSupabaseClientProvider.get());

          default: throw new AssertionError(id);
        }
      }
    }
  }
}
