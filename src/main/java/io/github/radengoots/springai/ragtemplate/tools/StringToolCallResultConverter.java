package io.github.radengoots.springai.ragtemplate.tools;

import java.lang.reflect.Type;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.execution.ToolCallResultConverter;

public class StringToolCallResultConverter implements ToolCallResultConverter {

	private static final Logger logger = LoggerFactory.getLogger(StringToolCallResultConverter.class);

	@Override
	public String convert(Object result, Type returnType) {
        if (result == null) {
            logger.debug("Tool returned null, converting to empty string.");
            return "";
        }
        
        // If the result is already a String, just return it.
        if (result instanceof String str) {
        	logger.debug("Converting tool result as-is.");
            return str;
        }
        
        logger.debug("Tool result is not a String, using toString(): {}", result.getClass().getName());
        return result.toString();
	}

}
