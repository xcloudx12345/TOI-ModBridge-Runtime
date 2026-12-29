using System;
using System.Reflection;
using System.IO;
using UnityEngine;
using Il2CppInterop.Runtime.InteropTypes.Arrays;
using J = UnityEngine.AndroidJNI;

namespace MOD_NgocB1 {
    // Unity owns all JNI calls. Local handles never survive a Unity tick.
    internal sealed class Bridge {
        IntPtr clazz, sync, poll, stop;
        static IntPtr Check(IntPtr value, string step) {
            if (J.ExceptionOccurred()!=IntPtr.Zero) {
                J.ExceptionClear(); throw new InvalidOperationException(step);
            }
            return value;
        }
        static IntPtr Need(IntPtr value, string step) {
            if(Check(value, step)==IntPtr.Zero) throw new InvalidOperationException(step);
            return value;
        }
        static IntPtr Class(string name) {return Need(J.FindClass(name),name);}
        static IntPtr Method(IntPtr c,string name,string sig,bool stat=false) {
            return Need(stat?J.GetStaticMethodID(c,name,sig):J.GetMethodID(c,name,sig),name);
        }
        static Il2CppStructArray<jvalue> Args(params IntPtr[] a) {
            var v=new jvalue[a.Length];
            for(int i=0;i<a.Length;i++) v[i].l=a[i];
            return v;
        }
        static IntPtr Activity() {
            IntPtr player=Class("com/unity3d/player/UnityPlayer");
            IntPtr field=Need(J.GetStaticFieldID(player,"currentActivity","Landroid/app/Activity;"),"currentActivity");
            return Need(J.GetStaticObjectField(player,field),"activity");
        }
        void Load(IntPtr activity) {
            IntPtr parent=Need(J.CallObjectMethod(activity,Method(Class("android/app/Activity"),"getClassLoader","()Ljava/lang/ClassLoader;"),Args()),"parent");
            byte[] bytes;
            using (Stream s=typeof(Bridge).Assembly.GetManifestResourceStream("jade.dex")) {
                using(var reader=new BinaryReader(s)) bytes=reader.ReadBytes((int)s.Length);
            }
            IntPtr data=Need(J.ToByteArray((Il2CppStructArray<byte>)bytes),"dex bytes");
            IntPtr buffer=Class("java/nio/ByteBuffer");
            IntPtr buf=Need(J.CallStaticObjectMethod(buffer,Method(buffer,"wrap","([B)Ljava/nio/ByteBuffer;",true),Args(data)),"buffer");
            IntPtr type=Class("dalvik/system/InMemoryDexClassLoader");
            IntPtr loader=Need(J.NewObject(type,Method(type,"<init>","(Ljava/nio/ByteBuffer;Ljava/lang/ClassLoader;)V"),Args(buf,parent)),"loader");
            IntPtr name=Need(J.NewStringUTF("ink.jade.Jade"),"name");
            IntPtr target=Need(J.CallObjectMethod(loader,Method(Class("java/lang/ClassLoader"),"loadClass","(Ljava/lang/String;)Ljava/lang/Class;"),Args(name)),"Jade");
            sync=Method(target,"sync","(Landroid/app/Activity;Ljava/lang/Class;Ljava/lang/Class;Ljava/lang/Class;Ljava/lang/String;)V",true);
            poll=Method(target,"poll","()Ljava/lang/String;",true);
            stop=Method(target,"stop","()V",true);
            clazz=Need(J.NewGlobalRef(target),"class ref");
        }
        static void Begin() {
            if(J.PushLocalFrame(32)<0){J.ExceptionClear();throw new InvalidOperationException("JNI frame");}
        }
        internal string Tick(string state,IntPtr tts,IntPtr keys,IntPtr editor) {
            Begin();
            try {
                if(state!=null) {
                    IntPtr activity=Activity();
                    if(clazz==IntPtr.Zero) Load(activity);
                    IntPtr payload=Need(J.NewString(state),"snapshot");
                    J.CallStaticVoidMethod(clazz,sync,Args(activity,tts,keys,editor,payload));
                    Check(IntPtr.Zero,"sync");
                }
                if(clazz==IntPtr.Zero)return null;
                string command=J.CallStaticStringMethod(clazz,poll,Args());
                Check(IntPtr.Zero,"poll"); return command;
            } finally {J.PopLocalFrame(IntPtr.Zero);}
        }
        internal void Close() {
            if(clazz==IntPtr.Zero)return;
            Begin();
            try {J.CallStaticVoidMethod(clazz,stop,Args());Check(IntPtr.Zero,"stop");}
            finally {J.DeleteGlobalRef(clazz);clazz=IntPtr.Zero;J.PopLocalFrame(IntPtr.Zero);}
        }
    }
}
