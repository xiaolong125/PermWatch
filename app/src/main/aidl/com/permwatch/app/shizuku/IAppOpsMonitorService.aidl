package com.permwatch.app.shizuku;

interface IAppOpsMonitorService {
    void destroy() = 16777114;
    boolean ping() = 1;
    String dumpWatchedAppOps() = 2;
}
