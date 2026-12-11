/*
 * Copyright (C) 2017-2026 Institute of Communication and Computer Systems (imu.iccs.gr)
 *
 * This Source Code Form is subject to the terms of the Mozilla Public License, v2.0, unless
 * Esper library is used, in which case it is subject to the terms of General Public License v2.0.
 * If a copy of the MPL was not distributed with this file, you can obtain one at
 * https://www.mozilla.org/en-US/MPL/2.0/
 */

package gr.iccs.imu.ems.control.properties;

import gr.iccs.imu.ems.api.comm.GROUPING;
import gr.iccs.imu.ems.util.KeystoreAndCertificateProperties;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;
import org.springframework.context.annotation.Configuration;
//import org.springframework.context.annotation.PropertySource;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import static gr.iccs.imu.ems.api.EmsConstant.EMS_PROPERTIES_PREFIX;

@Slf4j
@Data
@Validated
@Configuration
@ConfigurationProperties(prefix = EMS_PROPERTIES_PREFIX + "control")
/*@PropertySource(value = {
        "file:${EMS_CONFIG_DIR}/ems-server.yml",
        "file:${EMS_CONFIG_DIR}/ems-server.properties",
        "file:${EMS_CONFIG_DIR}/ems.yml",
        "file:${EMS_CONFIG_DIR}/ems.properties"
}, ignoreResourceNotFound = true)*/
public class ControlServiceProperties {
    public enum IpSetting {
        DEFAULT_IP,
        PUBLIC_IP
    }

    public enum ExecutionWare {
        CLOUDIATOR, PROACTIVE
    }

    public enum ModelIdRewriteMethod {
        URL_REWRITE, FULL_PATH_REWRITE, LAST_PATH_PART_REWRITE, NO_REWRITE,
        UUID_REWRITE, RANDOM_ID_REWRITE, EPOCH_MILLIS_REWRITE, W3C_TIMESTAMP_REWRITE
    }

    private boolean printBuildInfo;

    @Valid private IpSetting ipSetting = IpSetting.PUBLIC_IP;
    @Valid private ExecutionWare executionware = ExecutionWare.PROACTIVE;

    private String upperwareGrouping = GROUPING.GLOBAL.name();
    private String metasolverConfigurationUrl;
    private String notificationUrl;

    private Preload preload = new Preload();

    private boolean downloadModelsEnabled = false;
    private int downloadModelsMaxSize = 10 * 1024 * 1024;
    private ModelIdRewriteMethod modelIdRewriteMethod = ModelIdRewriteMethod.URL_REWRITE;
    private String modelIdRewritePattern = "model-%s.yaml";

    private boolean skipTranslation;
    private boolean skipMvvRetrieve;
    private boolean skipBrokerCep;
    private boolean skipBaguette;
    private boolean skipCollectors;
    private boolean skipMetasolver = true;
    private boolean skipNotification = true;

    private boolean deployAllGroupings;

    private String tcLoadFile;
    private String tcSaveFile;

    private boolean exitAllowed;
    @Min(1)
    private long exitGracePeriod = 10;
    private int exitCode = 0;

    private int requestCacheSize = 0;

    // control.ssl.** settings
    @NestedConfigurationProperty @Valid
    private KeystoreAndCertificateProperties ssl;

    @Data
    public static class Preload {
        private String appModel;
        private String cpModel;
    }
}
