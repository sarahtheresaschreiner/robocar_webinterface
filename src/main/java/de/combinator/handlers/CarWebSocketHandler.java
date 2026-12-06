package de.combinator.handlers;

import de.combinator.manager.SideManager;
import io.javalin.websocket.WsContext;
import io.javalin.websocket.WsMessageContext;

public class CarWebSocketHandler {

    private final SideManager sm;

    public CarWebSocketHandler(SideManager sm) {
        this.sm = sm;
        
    }

    public void onConnect(WsContext ctx) {
        System.out.println("Auto verbunden");
        sm.carConnected(ctx);
    }

    public void onMessage(WsMessageContext ctx) {
        String msg = ctx.message();
        sm.addLog(msg);
    }

    public void onClose(WsContext ctx) {
        System.out.println("Auto getrennt");
        sm.carDisconnected(ctx);
    }

    public void onError(WsContext ctx) {
        System.out.println("WebSocket-Fehler!");
        sm.carDisconnected(ctx);
    }



}
