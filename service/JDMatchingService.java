package service;

import java.util.Set;

public interface JDMatchingService {
    Set<String> findMissingKeywords(String resumeText, String jobDescription);
}
