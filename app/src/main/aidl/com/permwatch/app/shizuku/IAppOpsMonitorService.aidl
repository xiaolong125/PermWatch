package com.permwatch.app.shizuku;

interface IAppOpsMonitorService {
    void destroy() = 16777114;
    boolean ping() = 1;
    String dumpWatchedAppOps() = 2;
    String getNetworkBlockedUids() = 3;
    String setPackageNetworkingEnabled(String packageName, boolean enabled) = 4;
    String getPackageAppOps(String packageName) = 5;
    String setPackageAppOpMode(String packageName, String opName, String mode) = 6;
}
