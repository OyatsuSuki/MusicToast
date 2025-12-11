package oyatsu.baka.musictoast.client.util;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef;
import com.sun.jna.platform.win32.WinNT;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;
import oyatsu.baka.musictoast.client.config.MusictoastConfig.MonitoringMode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WindowUtils {

    public interface Psapi extends StdCallLibrary {
        Psapi INSTANCE = Native.load("psapi", Psapi.class);
        int GetModuleBaseNameW(WinNT.HANDLE hProcess, Pointer hModule, char[] lpBaseName, int nSize);
    }

    public static Map<String, String> getAllMusicStatus(List<String> allowedProcesses, MonitoringMode mode, String separator) {
        Map<String, String> statusMap = new HashMap<>();

        if (mode == MonitoringMode.DISABLED) return statusMap;

        User32.INSTANCE.EnumWindows((hwnd, arg) -> {
            if (mode == MonitoringMode.VISIBLE_ONLY) {
                if (!User32.INSTANCE.IsWindowVisible(hwnd)) return true;
            }

            char[] titleBuffer = new char[512];
            int len = User32.INSTANCE.GetWindowText(hwnd, titleBuffer, 512);
            if (len == 0) return true;

            String title = Native.toString(titleBuffer);

            if (title.isEmpty() || !title.contains(separator)) {
                return true;
            }

            String processName = getProcessName(hwnd);
            if (processName == null) return true;

            for (String allowed : allowedProcesses) {
                if (processName.equalsIgnoreCase(allowed)) {
                    if (!statusMap.containsKey(allowed)) {
                        statusMap.put(allowed, title);
                    }
                    break;
                }
            }

            return true;
        }, null);

        return statusMap;
    }

    private static String getProcessName(WinDef.HWND hwnd) {
        IntByReference pid = new IntByReference();
        User32.INSTANCE.GetWindowThreadProcessId(hwnd, pid);
        WinNT.HANDLE process = Kernel32.INSTANCE.OpenProcess(0x0400 | 0x0010, false, pid.getValue());
        if (process != null) {
            try {
                char[] buffer = new char[1024];
                if (Psapi.INSTANCE.GetModuleBaseNameW(process, null, buffer, 1024) > 0) {
                    return Native.toString(buffer);
                }
            } finally {
                Kernel32.INSTANCE.CloseHandle(process);
            }
        }
        return null;
    }
}