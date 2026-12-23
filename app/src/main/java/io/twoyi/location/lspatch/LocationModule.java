package io.twoyi.location.lspatch;

import android.location.Location;
import android.location.LocationManager;
import android.os.SystemClock;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/** Módulo Xposed: la app parcheada recibe siempre el punto de {@link FixedPoint}. */
public class LocationModule implements IXposedHookLoadPackage {

    private static final String TAG = "UbicacionLSPatch: ";
    private static boolean installed;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        // Una vez por proceso. "android" es el servidor del sistema (solo con LSPosed): no se toca.
        if (installed || "android".equals(lpparam.packageName)) {
            return;
        }
        installed = true;
        hook(Location.CREATOR.getClass(), "createFromParcel", new IncomingLocation());
        hook(LocationManager.class, "getLastKnownLocation", new LastKnownLocation());
        XposedBridge.log(TAG + "activo en " + lpparam.packageName);
    }

    private static void hook(Class<?> cls, String name, XC_MethodHook callback) {
        int count = 0;
        for (Method m : cls.getDeclaredMethods()) {
            if (!m.getName().equals(name) || Modifier.isAbstract(m.getModifiers())) {
                continue;
            }
            try {
                XposedBridge.hookMethod(m, callback);
                count++;
            } catch (Throwable t) {
                XposedBridge.log(t);
            }
        }
        if (count == 0) {
            XposedBridge.log(TAG + "no se pudo interceptar " + name);
        }
    }

    /**
     * Toda ubicación del sistema o de Google Play Services llega a la app serializada, y pasa por
     * Location.CREATOR. Las que la app crea por su cuenta (tiendas, destinos) no se modifican.
     */
    private static final class IncomingLocation extends XC_MethodHook {
        @Override
        protected void afterHookedMethod(MethodHookParam param) {
            if (!param.hasThrowable() && param.getResult() instanceof Location) {
                Location l = (Location) param.getResult();
                if (isSystemProvider(l.getProvider())) {
                    move(l);
                }
            }
        }
    }

    /** Si el equipo aún no tiene última ubicación conocida, devuelve el punto fijo en lugar de null. */
    private static final class LastKnownLocation extends XC_MethodHook {
        @Override
        protected void afterHookedMethod(MethodHookParam param) {
            if (param.hasThrowable()) {
                return; // Por ejemplo, la app no tiene permiso de ubicación.
            }
            Object result = param.getResult();
            if (result instanceof Location) {
                move((Location) result);
                return;
            }
            Object provider = param.args.length > 0 ? param.args[0] : null;
            if (provider instanceof String && isSystemProvider((String) provider)) {
                Location l = new Location((String) provider);
                l.setTime(System.currentTimeMillis());
                l.setElapsedRealtimeNanos(SystemClock.elapsedRealtimeNanos());
                l.setAccuracy(5f);
                move(l);
                param.setResult(l);
            }
        }
    }

    private static boolean isSystemProvider(String p) {
        return "gps".equals(p) || "network".equals(p) || "fused".equals(p) || "passive".equals(p);
    }

    private static void move(Location l) {
        long time = l.getTime() > 0 ? l.getTime() : System.currentTimeMillis();
        double[] p = FixedPoint.at(time);
        l.setLatitude(p[0]);
        l.setLongitude(p[1]);
        if (l.hasSpeed()) {
            l.setSpeed(0f);
        }
    }
}
