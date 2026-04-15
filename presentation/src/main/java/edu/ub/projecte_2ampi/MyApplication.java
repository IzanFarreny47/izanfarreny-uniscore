package edu.ub.projecte_2ampi;

import android.app.Application;

public class MyApplication extends Application {
    public AppContainer appContainer;

    @Override
    public void onCreate(){
        super.onCreate();
        // Initialize the AppContainer when the application starts
        appContainer = new AppContainer(this);
    }

    @SuppressWarnings("unused")
    public AppContainer getAppContainer() {
        return appContainer;
    }

    @SuppressWarnings("unused")
    public AppContainer.ViewModelFactory getViewModelFactory() {
        return appContainer.viewModelFactory;
    }
}
