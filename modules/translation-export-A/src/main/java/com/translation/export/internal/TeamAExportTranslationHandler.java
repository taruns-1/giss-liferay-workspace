package com.translation.export.internal;

import com.translation.export.api.TranslationExportHandler;
import com.liferay.portal.kernel.log.Log;
import com.liferay.portal.kernel.log.LogFactoryUtil;
import org.osgi.service.component.annotations.Component;

import javax.portlet.RenderRequest;
import javax.portlet.RenderResponse;

/**
 * @author Tarun Sunkara
 */
@Component(
        property = {
                TranslationExportHandler.COMPANY_ID_PROPERTY + "=37328916970888"
        },
        service = TranslationExportHandler.class
)
public class TeamAExportTranslationHandler implements TranslationExportHandler {

        @Override
        public String render(
                RenderRequest renderRequest, RenderResponse renderResponse) {

            _log.info(
                    "TeamAExportTranslationHandler rendering for current instance");

            return "/teamA.jsp";
        }

        private static final Log _log = LogFactoryUtil.getLog(
                TeamAExportTranslationHandler.class);

}
