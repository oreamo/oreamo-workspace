import { useState } from "react";

import { styled } from "@mui/material";

import { Button } from "@/components/common/button/Button";
import { Accordion } from "@/components/common/display/Accordion";
import { Callout } from "@/components/common/display/Callout";
import { Card } from "@/components/common/display/Card";
import { Text } from "@/components/common/display/Text";
import { Flex } from "@/components/common/layout/Flex";
import { ACTION } from "@/constants/action-constant";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useAuthorization } from "@/hooks/useAuthorization";
import { useCodeOptions } from "@/hooks/useCodeOptions";
import { useTranslate } from "@/hooks/useTranslate";
import { DataStatus } from "@/models/common-model";
import { PageLayout } from "@/pages/_components/PageLayout";
import { LLMConfigAccordion } from "@/pages/setting/service/llm/_components/LLMConfigAccordion";
import { LLMConfigForm } from "@/pages/setting/service/llm/_components/LLMConfigForm";
import { useLLMConfigs } from "@/resources/llm/useLLMConfigs";

export function LLMPage() {
  const [isAdding, setIsAdding] = useState(false);

  const { hasAction } = useAuthorization();
  const { translate } = useTranslate();
  const { getCodeOptions } = useCodeOptions(["LLM_TYPE"]);

  const { data: llmConfigs, isPending } = useLLMConfigs();

  const handleAddClick = () => {
    setIsAdding(true);
  };

  const handleAddClose = () => {
    setIsAdding(false);
  };

  if (isPending) return null;

  const hasCreateAction = hasAction(ACTION.ACT_LLM_CONFIG_CREATE);
  const enabledLLMConfigs = llmConfigs?.filter((llmConfig) => {
    return llmConfig.dataStatus === DataStatus.ENABLED;
  });
  const archivedLLMConfigs = llmConfigs?.filter((llmConfig) => {
    return llmConfig.dataStatus === DataStatus.ARCHIVED;
  });
  const defaultModels = getCodeOptions("LLM_TYPE").map((option) => {
    return {
      typeName: option.label,
      llmConfig: llmConfigs?.find((llmConfig) => {
        return llmConfig.llmType === option.value && llmConfig.isDefault;
      }),
    };
  });
  const isDefaultModelMissing = defaultModels.some((defaultModel) => {
    return !defaultModel.llmConfig;
  });
  const isDefaultModelConfigured =
    defaultModels.length > 0 && !isDefaultModelMissing;

  return (
    <PageLayout>
      {isDefaultModelMissing && (
        <Callout
          type="warning"
          title={translate(TRANSLATION_KEY.llm.message.DEFAULT_GUIDE_TITLE)}
        >
          <Text size="sm" whiteSpace="pre-line">
            {translate(TRANSLATION_KEY.llm.message.DEFAULT_GUIDE)}
          </Text>
        </Callout>
      )}
      {isDefaultModelConfigured && (
        <Callout
          type="success"
          title={translate(
            TRANSLATION_KEY.llm.message.DEFAULT_CONFIGURED_TITLE,
          )}
        >
          {defaultModels.map(({ typeName, llmConfig }) => {
            return (
              <Text key={llmConfig?.llmKey} size="sm">
                {llmConfig?.llmKey} ({typeName}, {llmConfig?.llmModel})
              </Text>
            );
          })}
          <Text size="sm">
            {translate(TRANSLATION_KEY.llm.message.DEFAULT_CONFIGURED_GUIDE)}
          </Text>
        </Callout>
      )}
      <Accordion.Group>
        {enabledLLMConfigs?.map((llmConfig) => {
          return (
            <LLMConfigAccordion key={llmConfig.llmKey} llmConfig={llmConfig} />
          );
        })}
      </Accordion.Group>
      {isAdding && (
        <Card>
          <Text weight="bold">
            {translate(TRANSLATION_KEY.llm.label.LLM_ADD)}
          </Text>
          <LLMConfigForm onClose={handleAddClose} />
        </Card>
      )}
      {!isAdding && (
        <StyledLLMPageContainer direction="column">
          <Button
            status="navigate"
            fullWidth
            startIconName="Add"
            disabled={!hasCreateAction}
            onClick={handleAddClick}
          >
            {translate(TRANSLATION_KEY.llm.label.LLM_ADD)}
          </Button>
        </StyledLLMPageContainer>
      )}
      {!!archivedLLMConfigs?.length && (
        <Flex direction="column" gap={2}>
          <Text weight="bold" color="secondary">
            {translate(TRANSLATION_KEY.llm.label.LLM_ARCHIVED)}
          </Text>
          <Accordion.Group>
            {archivedLLMConfigs.map((llmConfig) => {
              return (
                <LLMConfigAccordion
                  key={llmConfig.llmKey}
                  llmConfig={llmConfig}
                />
              );
            })}
          </Accordion.Group>
        </Flex>
      )}
    </PageLayout>
  );
}

const StyledLLMPageContainer = styled(Flex)(({ theme }) => ({
  "& > button": {
    padding: theme.spacing(3),

    border: `1px dashed ${theme.palette.scale[400]}`,
    borderRadius: theme.shape.borderRadiusScale.lg,

    color: theme.palette.text.secondary,

    "&:hover": {
      borderColor: theme.palette.primary.main,
      color: theme.palette.primary.main,
    },
  },
}));
