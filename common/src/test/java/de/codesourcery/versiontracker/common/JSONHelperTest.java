/**
 * Copyright 2018 Tobias Gierke <tobias.gierke@code-sourcery.de>
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package de.codesourcery.versiontracker.common;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class JSONHelperTest
{
    /**
     * A query request as sent by the enforcer rule when configured to use the JSON protocol
     * must survive serialization and parsing.
     */
    @Test
    public void testQueryRequestRoundtrip() throws Exception
    {
        final Artifact artifact = new Artifact();
        artifact.groupId = "org.apache.commons";
        artifact.artifactId = "commons-lang3";
        artifact.version = "3.11";
        artifact.type = "jar";

        final Blacklist blacklist = new Blacklist();
        blacklist.addIgnoredVersion( ".*-SNAPSHOT", Blacklist.VersionMatcher.REGEX );
        blacklist.addIgnoredVersion( "org.apache.commons", "3.12.0", Blacklist.VersionMatcher.EXACT );

        final QueryRequest request = new QueryRequest( ClientVersion.latest() );
        request.artifacts = List.of( artifact );
        request.blacklist = blacklist;

        final ObjectMapper mapper = JSONHelper.newObjectMapper();
        final String json = mapper.writeValueAsString( request );
        final APIRequest parsed = JSONHelper.parseAPIRequest( json, mapper );

        assertThat( parsed ).isEqualTo( request );
    }
}
