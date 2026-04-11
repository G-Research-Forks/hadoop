/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.apache.hadoop.fs.s3a.vast;

import java.io.IOException;

import org.apache.hadoop.fs.s3a.DefaultS3ClientFactory;
import software.amazon.awssdk.core.client.config.ClientOverrideConfiguration;

import org.apache.hadoop.conf.Configuration;

import static org.apache.hadoop.fs.s3a.Constants.DELETE_NON_EMPTY_DIRECTORY_ENABLED;

/**
 * S3 client factory that implements VAST specific requirements to delete
 * non-empty directories using the VAST trash folder feature. This requires
 * directory paths (keys) without trailing slashes. Trailing slashes are removed
 * from keys for DeleteObjectRequest requests only. This is done by the
 * {@link DeleteObjectWithoutTrailingSlashInterceptor}.
 */
public class VastS3ClientFactory extends DefaultS3ClientFactory {
  @Override
  protected ClientOverrideConfiguration.Builder createClientOverrideConfiguration(
      S3ClientCreationParameters parameters,
      Configuration conf) throws IOException {
    ClientOverrideConfiguration.Builder builder =
        super.createClientOverrideConfiguration(parameters, conf);
    if (conf.getBoolean(DELETE_NON_EMPTY_DIRECTORY_ENABLED, false)) {
      builder.addExecutionInterceptor(new DeleteObjectWithoutTrailingSlashInterceptor());
    }
    return builder;
  }
}