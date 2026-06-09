package com.translation.export.dispatcher.internal;

import com.translation.export.api.TranslationExportHandler;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMap;
import com.liferay.osgi.service.tracker.collections.map.ServiceTrackerMapFactory;
import com.liferay.portal.kernel.portlet.bridges.mvc.MVCRenderCommand;
import com.liferay.portal.kernel.theme.ThemeDisplay;
import com.liferay.portal.kernel.util.WebKeys;

import javax.portlet.PortletException;
import javax.portlet.RenderRequest;
import javax.portlet.RenderResponse;

import org.osgi.framework.BundleContext;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Deactivate;
import org.osgi.service.component.annotations.Reference;

/**
 * Single MVCRenderCommand override for /translation/export_translation.
 *
 * <p>This is the ONLY component that overrides this action across the whole
 * server.  It owns the service.ranking and simply routes to whichever
 * {@link TranslationExportHandler} is registered for the current virtual
 * instance (companyId).
 *
 * <p>If no handler is registered for the current companyId,
 * the dispatcher returns SKIP_DISPATCH so Liferay's default behaviour runs.
 *
 * <p>Routing is done via Liferay's {@code ServiceTrackerMap}, keyed on the
 * {@link TranslationExportHandler#COMPANY_ID_PROPERTY} OSGi service property.
 * The map is fully dynamic: deploying or undeploying a handler bundle is
 * reflected immediately without restarting this component.
 *
 * @see TranslationExportHandler
 */
@Component(
        property = {
                "javax.portlet.name=com_liferay_translation_web_internal_portlet_TranslationPortlet",
                "mvc.command.name=/translation/export_translation",
                "service.ranking:Integer=1000"
        },
        service = MVCRenderCommand.class
)
public class DispatchingExportTranslationMVCRenderCommand
        implements MVCRenderCommand {

    @Override
    public String render(
            RenderRequest renderRequest, RenderResponse renderResponse)
            throws PortletException {

        String originalJspPath = _originalMVCRenderCommand.render(
                renderRequest, renderResponse);

        ThemeDisplay themeDisplay = (ThemeDisplay) renderRequest.getAttribute(
                WebKeys.THEME_DISPLAY);

        long companyId = themeDisplay.getCompanyId();

        TranslationExportHandler handler = _serviceTrackerMap.getService(
                String.valueOf(companyId));

        if (handler != null) {
            // Delegate entirely to the virtual-instance-specific handler.
            return handler.render(renderRequest, renderResponse);
        }

        // No handler registered for this companyId.
        // Fall through to Liferay's out-of-the-box behaviour.
        return originalJspPath;
    }


    @Activate
    protected void activate(BundleContext bundleContext) {
        // ServiceTrackerMap keyed by the "translation.export.company.id"
        // OSGi service property
        _serviceTrackerMap = ServiceTrackerMapFactory.openSingleValueMap(
                bundleContext,
                TranslationExportHandler.class,
                TranslationExportHandler.COMPANY_ID_PROPERTY);
    }

    @Deactivate
    protected void deactivate() {
        _serviceTrackerMap.close();
    }


    @Reference(
            target = "(component.name=com.liferay.translation.web.internal.portlet.action.ExportTranslationMVCRenderCommand)"
    )
    private MVCRenderCommand _originalMVCRenderCommand;

    private ServiceTrackerMap<String, TranslationExportHandler>
            _serviceTrackerMap;

}
