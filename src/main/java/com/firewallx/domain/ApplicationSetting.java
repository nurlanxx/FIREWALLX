package com.firewallx.domain;
import jakarta.persistence.*;
@Entity @Table(name="application_settings") public class ApplicationSetting { @Id private String settingKey; private String settingValue; public ApplicationSetting(){} public ApplicationSetting(String k,String v){settingKey=k;settingValue=v;} public String getSettingKey(){return settingKey;} public String getSettingValue(){return settingValue;} public void setSettingValue(String v){settingValue=v;} }
