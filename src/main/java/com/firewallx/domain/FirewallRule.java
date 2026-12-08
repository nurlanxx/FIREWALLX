package com.firewallx.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.Instant;

@Entity @Table(name="firewall_rules")
public class FirewallRule {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @NotBlank @Size(max=100) private String name;
    @NotBlank private String sourceIp="ANY";
    @NotBlank private String destinationIp="ANY";
    @NotBlank private String port="ANY";
    @NotBlank private String protocol="ANY";
    @NotBlank private String direction="ANY";
    @NotBlank private String action="DROP";
    @Min(0) private int priority=100;
    private boolean enabled=true;
    @Size(max=500) private String description="";
    private Instant createdAt=Instant.now();
    private Instant updatedAt=Instant.now();
    @PreUpdate void touch(){updatedAt=Instant.now();}
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getSourceIp(){return sourceIp;} public void setSourceIp(String v){sourceIp=v;}
    public String getDestinationIp(){return destinationIp;} public void setDestinationIp(String v){destinationIp=v;}
    public String getPort(){return port;} public void setPort(String v){port=v;}
    public String getProtocol(){return protocol;} public void setProtocol(String v){protocol=v;}
    public String getDirection(){return direction;} public void setDirection(String v){direction=v;}
    public String getAction(){return action;} public void setAction(String v){action=v;}
    public int getPriority(){return priority;} public void setPriority(int v){priority=v;}
    public boolean isEnabled(){return enabled;} public void setEnabled(boolean v){enabled=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;} public Instant getUpdatedAt(){return updatedAt;}
}
