package org.vilojona.demomcpserver;

import io.quarkiverse.mcp.server.Tool;

public class SimpleTool {
	@Tool(description = "A simple tool that greets the user")
	public String sayHello(String name) {
		return "Hello, holita, holaaaaaaa, " + name + "!";
	}

}
