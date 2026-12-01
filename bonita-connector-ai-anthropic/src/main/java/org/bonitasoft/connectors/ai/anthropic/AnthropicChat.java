/**
 * Copyright (C) 2025 BonitaSoft S.A.
 * BonitaSoft, 32 rue Gustave Eiffel - 38000 Grenoble
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 2.0 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */
package org.bonitasoft.connectors.ai.anthropic;

import dev.langchain4j.model.anthropic.AnthropicChatModel;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import org.bonitasoft.connectors.ai.AiChat;
import org.bonitasoft.connectors.ai.AiConfiguration;

public interface AnthropicChat extends AiChat<AnthropicChatModel> {

    String DEFAULT_MODEL = "claude-sonnet-4-6";

    @Override
    default AnthropicChatModel getChatModel() {
        AiConfiguration configuration = getConfiguration();
        boolean enableDebugLogging = configuration.isEnableDebugLogging();
        var chatModelBuilder =
                AnthropicChatModel.builder().logRequests(enableDebugLogging).logResponses(enableDebugLogging);
        // API Key
        chatModelBuilder.apiKey(configuration.getApiKey());
        // Base URL override
        configuration.getBaseUrl().ifPresent(chatModelBuilder::baseUrl);
        // Chat model name (default to claude-sonnet-4-6)
        chatModelBuilder.modelName(configuration.getChatModelName().orElse(DEFAULT_MODEL));
        // Temperature
        configuration.getModelTemperature().ifPresent(chatModelBuilder::temperature);
        // Top P
        configuration.getTopP().ifPresent(chatModelBuilder::topP);
        // Max output tokens (sent as max_tokens, mandatory for the Anthropic API:
        // without it LangChain4j falls back to 1024 and long answers are truncated)
        configuration.getMaxOutputTokens().ifPresent(chatModelBuilder::maxTokens);
        // Request timeout
        configuration
                .getRequestTimeout()
                .ifPresent(timeout -> chatModelBuilder.timeout(Duration.of(timeout, ChronoUnit.MILLIS)));
        return chatModelBuilder.build();
    }
}
