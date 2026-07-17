package com.cracker.design;

import java.util.List;

public record DesignEntry(String name, List<String> versions, int defaultDelay, int instantLineCalls) {}