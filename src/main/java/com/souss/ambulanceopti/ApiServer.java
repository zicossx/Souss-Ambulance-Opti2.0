package com.souss.ambulanceopti;

import com.souss.ambulanceopti.controller.AmbulanceAllHandler;
import com.souss.ambulanceopti.controller.AmbulanceAvailableHandler;
import com.souss.ambulanceopti.controller.AutoDispatchHandler;
import com.souss.ambulanceopti.controller.MissionCompleteHandler;
import com.souss.ambulanceopti.controller.MissionDispatchHandler;
import com.souss.ambulanceopti.service.AmbulanceService;
import com.souss.ambulanceopti.service.MissionService;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class ApiServer {

    public static void main(String[] args) throws IOException {
        int port = 8080;

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newFixedThreadPool(10));

        // Instanciation "pure Java" des services (eux-mêmes branchés aux repositories JDBC)
        AmbulanceService ambulanceService = new AmbulanceService();
        MissionService missionService = new MissionService();

        // Routes principales
        server.createContext("/api/ambulances/all", new AmbulanceAllHandler(ambulanceService));
        server.createContext("/api/ambulances/available", new AmbulanceAvailableHandler(ambulanceService));
        server.createContext("/api/missions/dispatch", new MissionDispatchHandler(missionService));
        server.createContext("/api/missions/complete", new MissionCompleteHandler(missionService));
        server.createContext("/api/missions/autodispatch", new AutoDispatchHandler(missionService));

        server.start();
        System.out.println("Souss-Ambulance-Opti API server started on http://localhost:" + port);
    }
}
