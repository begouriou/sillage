package com.cideco.ref;

import java.util.regex.Pattern;

public class Constants {
	
	/*public static final String EQUATION_VALUE_VARNAME = "$VAL";
	public static final String CHANNEL_VALUE_VARNAME = "$CHAN";
	public static final String READING_VARNAME = "$READ";
	public static final String CHANNEL_VALUE_CLEANVARNAME = "\\$CHAN";
	public static final String READING_VALUE_CLEANVARNAME = "\\$READ";
	public static final Pattern CHANNEL_VALUE_PATTERN = Pattern.compile("\\$CHAN\\(([^\\)]*)\\)");
	public static final Pattern CHANNEL_BRO_VALUE = Pattern.compile("\\$\\d+");
	public static final Pattern ORIGINAL_READING_PATTERN = Pattern.compile("\\$READ\\(([^\\)]*)\\)");*/
	
	public static final String EQUATION_VALUE_VARNAME = "$VAL";
	public static final String CALCULATED_VALUE = "CALC";
	public static final String EQUATION_VARIABLE = "VAR";
	public static final Pattern CHANNEL_BRO_PATTERN = Pattern.compile("\\$C(\\d+)");
	public static final Pattern OTHER_READING_PATTERN = Pattern.compile("\\$(CALC|ORIG)\\{([^\\_]+)\\_([0-9]+)\\}");
	
	public static final String CLASS_SEPARATOR = "-";
	
	public static final Pattern EXTENSION_PATTERN = Pattern.compile("[^\\.]*\\.(.*)$");
	
	public static final String CIDECO_MANUF = "CIDECO";
	
	public static final long GRAPH_INTERVAL_THRESHOLD = 60*60*24*14; //max interval in seconds
	public static final long TWO_MONTHS_INTERVAL = 60*60*24*60; //max interval in seconds
	
}
