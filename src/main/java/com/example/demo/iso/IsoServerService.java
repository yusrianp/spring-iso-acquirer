package com.example.demo.iso;

import java.io.IOException;

import org.jpos.iso.ISOException;
import org.jpos.iso.ISOMsg;
import org.jpos.iso.ISOPackager;
import org.jpos.iso.ISORequestListener;
import org.jpos.iso.ISOServer;
import org.jpos.iso.ISOSource;
import org.jpos.iso.ServerChannel;
import org.jpos.iso.channel.ASCIIChannel;
import org.jpos.iso.packager.GenericPackager;
import org.jpos.util.Logger;
import org.jpos.util.SimpleLogListener;
import org.jpos.util.ThreadPool;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Service
public class IsoServerService {

    private final org.slf4j.Logger log = LoggerFactory.getLogger(IsoServerService.class);

    private Thread serverThread;
    private ISOServer isoServer;

    private final ISOPackager packager;
    private final int port;
    private final ISORequestListenerImpl requestListener;

    public IsoServerService(ISOPackager packager,
                            @Value("${iso.server.port}") int port,
                            ISORequestListenerImpl requestListener) {
        this.packager = packager;
        this.port = port;
        this.requestListener = requestListener;
    }
    
    @PostConstruct
    public void start() throws ISOException, IOException {
        // ServerChannel untuk server: ASCIIChannel memiliki constructor (ISOPackager p, ServerSocket s)
        // jPOS memungkinkan Anda membuat "ServerChannel" dengan port secara langsung:
        ServerChannel serverChannel = new ASCIIChannel(packager); // server template channel
        // buat ISOServer: (port, ServerChannel, backlog)
        isoServer = new ISOServer(port, serverChannel, null);
        // tambahkan request listener
        isoServer.addISORequestListener(requestListener);

        // optional: enable jPOS util logger
        Logger jposLogger = new Logger();
        jposLogger.addListener(new SimpleLogListener());
        isoServer.setLogger(jposLogger, "isoserver");

        serverThread = new Thread(isoServer, "jpos-isoserver");
        serverThread.start();
        log.info("ISOServer started on port {}", port);
    }
    
    @PreDestroy
    public void stop() {
        if (isoServer != null) {
            isoServer.shutdown();
            log.info("ISOServer stopped");
        }
        if (serverThread != null) {
            serverThread.interrupt();
        }
    }
    
  
}
