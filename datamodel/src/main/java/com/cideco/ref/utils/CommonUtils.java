package com.cideco.ref.utils;

import java.text.Normalizer;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.cideco.ref.monitoring.DeviceType;
import com.cideco.ref.security.Protectable;

public class CommonUtils {

	public static final String DEFAULT_SPLIT_CHARACTER = " ";
	public static final String PERMISSIONS_SEP = "_";
	public static final String NAME_SEPARATOR = "_";
	public static final String LIST_SEPARATOR = "-";
	public static final String MONNIT_PREFIX = "MN" + NAME_SEPARATOR;

	public static final List<String> DEVICE_TYPES_WITHOUT_MEASURES = List.of(DeviceType.COMM.toString(),
			DeviceType.GATW.toString(), DeviceType.REPE.toString());

	public static final DateTimeFormatter getInstantFormatter(String pattern) {
		return new DateTimeFormatterBuilder().appendPattern(pattern)
				.toFormatter().withZone(ZoneId.systemDefault());
	}

	public static final DateTimeFormatter getInstantFormatter(String pattern, ZoneId zone) {
		return new DateTimeFormatterBuilder().appendPattern(pattern)
				.toFormatter().withZone(zone);
	}

	public static final <T> List<List<T>> splitList(List<T> liste, int sliceSize) {
		if (liste != null && sliceSize < liste.size()) {
			List<List<T>> result = new ArrayList<List<T>>();
			int cpt = 0;
			while (cpt < liste.size()) {
				int sizeNextSlice = Math.min(liste.size() - cpt, sliceSize);
				result.add(liste.subList(cpt, cpt + sizeNextSlice));
				cpt += sizeNextSlice;
			}
			return result;
		}
		return Arrays.asList(liste);
	}

	public static final <T> List<Set<T>> splitSet(Set<T> baseliste, int sliceSize) {
		if (baseliste != null && !baseliste.isEmpty()) {
			List<Set<T>> result = new ArrayList<Set<T>>();
			Iterator<T> iter = baseliste.iterator();
			Set<T> currentRes = null;
			while (iter.hasNext()) {
				if (currentRes == null) {
					currentRes = new HashSet<T>();
				}
				while (iter.hasNext() && currentRes.size() < sliceSize) {
					currentRes.add(iter.next());
				}
				result.add(currentRes);
			}
			return result;
		}
		return new ArrayList<Set<T>>();
	}

	public static final List<Set<Integer>> splitSetLong(Set<Long> baseliste, int sliceSize) {
		if (baseliste != null && !baseliste.isEmpty()) {
			List<Set<Integer>> result = new ArrayList<Set<Integer>>();
			Iterator<Long> iter = baseliste.iterator();
			Set<Integer> currentRes = null;
			while (iter.hasNext()) {
				if (currentRes == null) {
					currentRes = new HashSet<Integer>();
				}
				while (iter.hasNext() && currentRes.size() < sliceSize) {
					currentRes.add(iter.next().intValue());
				}
				result.add(currentRes);
			}
			return result;
		}
		return new ArrayList<Set<Integer>>();
	}

	public static final <T> List<T> paginateFromList(List<T> liste, int numPage, int sizePage) {
		if (liste != null) {
			int start = Math.min(numPage * sizePage, liste.size());
			int stop = Math.min((numPage + 1) * sizePage, liste.size());
			return liste.subList(start, stop);
		}
		return liste;
	}

	public static final DateTimeFormatter getInstantISOFormatter() {
		return DateTimeFormatter.ISO_DATE_TIME.withZone(ZoneId.systemDefault());
	}

	public static final DateTimeFormatter getInstantISOOffsetFormatter() {
		return DateTimeFormatter.ISO_OFFSET_DATE_TIME.withZone(ZoneId.systemDefault());
	}

	public static final ZoneId getTimeZone() {
		return ZoneId.of("Europe/Paris");
	}

	public static final String normalizeStringLowerCase(String input) {
		String s = Normalizer.normalize(input.trim().toLowerCase(), Normalizer.Form.NFD);
		s = s.replaceAll("[\\p{InCombiningDiacriticalMarks}]", "");
		return s;
	}

	public static final String cleanAndNormalizeStringLowerCase(String input) {
		String s = input.replaceAll("\\s", "_").toLowerCase();
		s = Normalizer.normalize(s, Normalizer.Form.NFD);
		s = s.replaceAll("[\\p{InCombiningDiacriticalMarks}]", "");
		return s;
	}

	public static final String cleanAndNormalizeStringUpperCase(String input) {
		String s = input.replaceAll("\\s", "_").toUpperCase();
		s = Normalizer.normalize(s, Normalizer.Form.NFD);
		s = s.replaceAll("[\\p{InCombiningDiacriticalMarks}]", "");
		return s;
	}

	public static final String[] cleanNormalizeAndSplitStringLowerCase(String input, String separator) {
		return normalizeStringLowerCase(input).replaceAll("[^a-z0-9]", separator).split(separator);
	}

	public static final String limitStackTracePrint(Exception e, int linesNumber) {
		StringBuilder sb = new StringBuilder();
		sb.append(e.getMessage()).append("\n");
		StackTraceElement elements[] = e.getStackTrace();
		int size = linesNumber > elements.length ? elements.length : linesNumber;
		for (int iline = 0; iline < size; iline++) {
			sb.append(elements[iline].toString()).append("\n");
		}
		return sb.toString();
	}

	public static final List<String> cascadeConcat(List<String> content, String separator) {
		List<String> results = new ArrayList<String>();
		content.stream().forEach(contentPart -> results
				.add(results.isEmpty() ? contentPart : (results.get(results.size() - 1) + separator + contentPart)));
		return results;
	}

	public static final List<String> generatePermissions(Protectable protectable) {
		return CommonUtils.cascadeConcat(protectable.getPermissionsFields(), CommonUtils.PERMISSIONS_SEP);
	}

	public static final String generatePermissionFullPath(Protectable protectable) {
		return protectable.getPermissionsFields().stream().collect(Collectors.joining(CommonUtils.PERMISSIONS_SEP));
	}

}
