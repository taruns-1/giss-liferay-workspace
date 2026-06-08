package com.translation.export.api;

import javax.portlet.PortletException;
import javax.portlet.RenderRequest;
import javax.portlet.RenderResponse;

import org.osgi.annotation.versioning.ProviderType;

/**
 * SPI for per-virtual-instance customisation of the
 * /translation/export_translation render action.
 *
 * <p>Implementations must be registered as OSGi components with the
 * {@link #COMPANY_ID_PROPERTY} set to the numeric companyId of the
 * virtual instance they serve.
 *
 * <pre>
 * &#64;Component(
 *     property = TranslationExportHandler.COMPANY_ID_PROPERTY + "=10001",
 *     service  = TranslationExportHandler.class
 * )
 * </pre>
 *
 * <p>The dispatcher module picks up all registered handlers via a
 * {@code ServiceTrackerMap} keyed by this property and delegates to the
 * correct one at render time.
 *
 * <p>Each team maintains their own bundle.  The only shared artefact is
 * this interface — neither team needs to read or modify the other's code.
 *
 * @author  Tarun Sunkara
 */
@ProviderType
public interface TranslationExportHandler {

    /**
     * OSGi service property key used to declare which companyId this
     * handler serves.
     */
    String COMPANY_ID_PROPERTY = "translation.export.company.id";

    /**
     * Executes the export-translation render logic for one virtual instance.
     *
     * @param  request  the portlet render request
     * @param  response the portlet render response
     * @return the path to the JSP/template to render, or
     *         {@code MVCRenderCommand#MVC_PATH_VALUE_SKIP_DISPATCH} to skip
     * @throws PortletException on render error
     */
    String render(RenderRequest request, RenderResponse response)
            throws PortletException;

}
