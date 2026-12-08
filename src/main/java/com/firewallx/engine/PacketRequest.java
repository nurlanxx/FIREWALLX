package com.firewallx.engine;
import jakarta.validation.constraints.*;
public record PacketRequest(@NotBlank String sourceIp,@NotBlank String destinationIp,@Min(0) @Max(65535) int port,@NotBlank String protocol,@NotBlank String direction) {}
