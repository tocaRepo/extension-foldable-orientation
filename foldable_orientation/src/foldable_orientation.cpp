#include <dmsdk/sdk.h>

#if defined(DM_PLATFORM_ANDROID)
#include <dmsdk/dlib/android.h>

static jobject g_controller = 0;
static jmethodID g_refresh = 0;
static jmethodID g_detach = 0;

static bool CheckJavaCall(JNIEnv* env)
{
    if (!env->ExceptionCheck())
        return true;

    env->ExceptionDescribe();
    env->ExceptionClear();
    dmLogWarning("Foldable Orientation: Android call failed");
    return false;
}

static void AttachController(JNIEnv* env, jobject activity, jclass controller_class)
{
    jmethodID attach = env->GetStaticMethodID(controller_class, "attach",
        "(Landroid/app/Activity;)Lcom/tocarepo/foldableorientation/FoldableOrientation;");
    if (!CheckJavaCall(env) || !attach)
        return;

    g_refresh = env->GetMethodID(controller_class, "refresh", "()V");
    if (!CheckJavaCall(env) || !g_refresh)
        return;

    g_detach = env->GetMethodID(controller_class, "detach", "()V");
    if (!CheckJavaCall(env) || !g_detach)
        return;

    jobject controller = env->CallStaticObjectMethod(controller_class, attach, activity);
    // A null controller means that this device does not advertise a hinge sensor.
    if (CheckJavaCall(env) && controller)
    {
        g_controller = env->NewGlobalRef(controller);
        env->DeleteLocalRef(controller);
        CheckJavaCall(env);
    }
}

static dmExtension::Result Initialize(dmExtension::Params*)
{
    dmAndroid::ThreadAttacher thread;
    JNIEnv* env = thread.GetEnv();
    ANativeActivity* activity = thread.GetActivity();
    if (!env || !activity || g_controller)
        return dmExtension::RESULT_OK;

    jclass controller_class = dmAndroid::LoadClass(env, activity->clazz,
        "com.tocarepo.foldableorientation.FoldableOrientation");
    if (CheckJavaCall(env) && controller_class)
    {
        AttachController(env, activity->clazz, controller_class);
        env->DeleteLocalRef(controller_class);
    }
    return dmExtension::RESULT_OK;
}

static void OnEvent(dmExtension::Params*, const dmExtension::Event* event)
{
    if (event->m_Event != dmExtension::EVENT_ID_ACTIVATEAPP || !g_controller)
        return;

    dmAndroid::ThreadAttacher thread;
    JNIEnv* env = thread.GetEnv();
    if (env)
    {
        env->CallVoidMethod(g_controller, g_refresh);
        CheckJavaCall(env);
    }
}

static dmExtension::Result Finalize(dmExtension::Params*)
{
    if (!g_controller)
        return dmExtension::RESULT_OK;

    dmAndroid::ThreadAttacher thread;
    JNIEnv* env = thread.GetEnv();
    if (env)
    {
        env->CallVoidMethod(g_controller, g_detach);
        CheckJavaCall(env);
        env->DeleteGlobalRef(g_controller);
        g_controller = 0;
    }
    return dmExtension::RESULT_OK;
}

DM_DECLARE_EXTENSION(FoldableOrientation, "FoldableOrientation", 0, 0, Initialize, 0, OnEvent, Finalize)

#else
DM_DECLARE_EXTENSION(FoldableOrientation, "FoldableOrientation", 0, 0, 0, 0, 0, 0)
#endif
