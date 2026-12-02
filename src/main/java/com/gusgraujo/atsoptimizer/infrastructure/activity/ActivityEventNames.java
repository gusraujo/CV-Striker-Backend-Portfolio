package com.gusgraujo.atsoptimizer.infrastructure.activity;

public final class ActivityEventNames {

    public static final String USER_REGISTERED = "user_registered";
    public static final String USER_LOGIN_SUCCEEDED = "user_login_succeeded";
    public static final String USER_LOGIN_FAILED = "user_login_failed";
    public static final String PASSWORD_RESET_REQUESTED = "password_reset_requested";

    public static final String RESUME_CREATED = "resume_created";
    public static final String RESUME_UPDATED = "resume_updated";
    public static final String RESUME_PDF_IMPORT_STARTED = "resume_pdf_import_started";
    public static final String RESUME_PDF_IMPORT_FAILED = "resume_pdf_import_failed";
    public static final String RESUME_PDF_IMPORT_SUCCEEDED = "resume_pdf_import_succeeded";

    public static final String JOB_PREVIEW_REQUESTED = "job_preview_requested";
    public static final String JOB_SEARCH_REQUESTED = "job_search_requested";
    public static final String JOB_SEARCH_COMPLETED = "job_search_completed";
    public static final String JOB_SEARCH_FAILED = "job_search_failed";
    public static final String MATCH_REQUESTED = "match_requested";
    public static final String MATCH_FAILED = "match_failed";
    public static final String MATCH_COMPLETED = "match_completed";
    public static final String RESUME_IMPROVE_REQUESTED = "resume_improve_requested";
    public static final String RESUME_IMPROVE_FAILED = "resume_improve_failed";
    public static final String RESUME_IMPROVE_COMPLETED = "resume_improve_completed";
    public static final String RESUME_REWRITE_REQUESTED = "resume_rewrite_requested";
    public static final String RESUME_REWRITE_FAILED = "resume_rewrite_failed";
    public static final String RESUME_REWRITE_COMPLETED = "resume_rewrite_completed";
    public static final String RESUME_TRANSLATE_REQUESTED = "resume_translate_requested";
    public static final String RESUME_TRANSLATE_FAILED = "resume_translate_failed";
    public static final String RESUME_TRANSLATE_COMPLETED = "resume_translate_completed";

    public static final String LINKEDIN_PDF_IMPORT_STARTED = "linkedin_pdf_import_started";
    public static final String LINKEDIN_PDF_IMPORT_SUCCEEDED = "linkedin_pdf_import_succeeded";
    public static final String LINKEDIN_PDF_IMPORT_FAILED = "linkedin_pdf_import_failed";

    public static final String CREDITS_PURCHASE_STARTED = "credits_purchase_started";
    public static final String CREDITS_PURCHASE_FAILED = "credits_purchase_failed";
    public static final String CREDITS_PURCHASE_COMPLETED = "credits_purchase_completed";

    private ActivityEventNames() {
    }
}
