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
import java.net.URI;

import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.s3a.S3AFileSystem;

import static org.apache.hadoop.fs.s3a.Constants.CUSTOM_REQUEST_HEADERS_S3_PREFIX;
import static org.apache.hadoop.fs.s3a.Constants.DELETE_NON_EMPTY_DIRECTORY_ENABLED;
import static org.apache.hadoop.fs.s3a.Constants.S3_CLIENT_FACTORY_IMPL;

/**
 * An S3AFileSystem that uses VAST specific features.
 *
 * S3AFileSystem supports deleting non-empty directories without deleting
 * contained files individually but with a single delete request.
 *
 * This is enabled via:
 *   fs.s3a.delete.non-empty-directory.enabled=true
 *
 * If this is enabled, the VastS3AFileSystem uses the trash folder feature
 * to implement deleting non-empty directories with a single delete request.
 *
 * This feature requires these changes w.r.t. the S3AFileSystem:
 * - remove trailing slashes from directory paths (keys)
 * - send HTTP header x-amz-delete-contents: true
 *   for DeleteObjectRequest requests only
 */
public class VastS3AFileSystem extends S3AFileSystem {
  @Override
  public void initialize(URI name, Configuration conf) throws IOException {
    if (conf.getBoolean(DELETE_NON_EMPTY_DIRECTORY_ENABLED, false)) {
      // the client factory will remove trailing slashes from DeleteObjectRequest keys
      conf.set(S3_CLIENT_FACTORY_IMPL, VastS3ClientFactory.class.getName());
      // this enables the VAST trash folder feature for DeleteObjectRequest requests only
      conf.set(CUSTOM_REQUEST_HEADERS_S3_PREFIX + "DeleteObjectRequest", "x-amz-delete-contents=true");
    }
    super.initialize(name, conf);
  }
}