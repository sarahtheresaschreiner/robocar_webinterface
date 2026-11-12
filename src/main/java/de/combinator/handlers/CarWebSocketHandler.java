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
        ctx.send("Welcome");
        sm.setCtx(ctx);
    }

    public void onMessage(WsMessageContext ctx) {
        System.out.println(ctx.message());
    }

    public void onClose(WsContext ctx) {
        System.out.println("Auto getrennt");
    }

    public void onError(WsContext ctx) {
        System.out.println("WebSocket-Fehler!");
    }



}
