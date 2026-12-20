import { useFormState } from "react-hook-form";

import { ActionButton } from "@/components/common/button/ActionButton";
import { Button } from "@/components/common/button/Button";
import { IconButton } from "@/components/common/button/IconButton";
import { Text } from "@/components/common/display/Text";
import { Flex } from "@/components/common/layout/Flex";
import { DetailForm } from "@/components/data-form/components/DetailForm";
import { SelectInputField } from "@/components/data-form/components/SelectInputField";
import { TextInputField } from "@/components/data-form/components/TextInputField";
import { useDataForm } from "@/components/data-form/hooks/useDataForm";
import { ACTION } from "@/constants/action-constant";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useAuthorization } from "@/hooks/useAuthorization";
import { useCodeOptions } from "@/hooks/useCodeOptions";
import { useKeyConverter } from "@/hooks/useKeyConverter";
import { useTranslate } from "@/hooks/useTranslate";
import { DataStatus } from "@/models/common-model";
import { LLMConfig, LLMConfigSave } from "@/models/llm-model";
import { useLLMConfigArchive } from "@/resources/llm/useLLMConfigArchive";
import { useLLMConfigDefaultUpdate } from "@/resources/llm/useLLMConfigDefaultUpdate";
import { useLLMConfigDelete } from "@/resources/llm/useLLMConfigDelete";
import { useLLMConfigRestore } from "@/resources/llm/useLLMConfigRestore";
import { useLLMConfigSave } from "@/resources/llm/useLLMConfigSave";
import { useLLMConfigTest } from "@/resources/llm/useLLMConfigTest";
import { useLLMConfigUpdate } from "@/resources/llm/useLLMConfigUpdate";
import { useSystemConfirm } from "@/stores/system-dialog-store";
import { useSystemToast } from "@/stores/system-toast-store";

interface LLMConfigFormProps {
  llmConfig?: LLMConfig;
  onClose?: () => void;
}

export function LLMConfigForm({ llmConfig, onClose }: LLMConfigFormProps) {
  const confirm = useSystemConfirm();
  const toast = useSystemToast();

  const { hasAction } = useAuthorization();
  const { getCodeOptions } = useCodeOptions(["LLM_TYPE", "LLM_PROVIDER"]);
  const { convertInputToKey } = useKeyConverter();
  const { translate } = useTranslate();

  const hasUpdateAction = hasAction(ACTION.ACT_LLM_CONFIG_UPDATE);
  const hasConnectionTestAction = hasAction(
    ACTION.ACT_LLM_CONFIG_CONNECTION_TEST,
  );

  const { mutate: saveLLMConfig } = useLLMConfigSave();
  const { mutate: updateLLMConfig } = useLLMConfigUpdate({
    llmKey: llmConfig?.llmKey,
  });
  const { mutate: updateDefaultLLMConfig } = useLLMConfigDefaultUpdate({
    llmKey: llmConfig?.llmKey,
  });
  const { mutate: archiveLLMConfig } = useLLMConfigArchive({
    llmKey: llmConfig?.llmKey,
  });
  const { mutate: restoreLLMConfig } = useLLMConfigRestore({
    llmKey: llmConfig?.llmKey,
  });
  const { mutate: deleteLLMConfig } = useLLMConfigDelete({
    llmKey: llmConfig?.llmKey,
  });
  const { mutate: testLLMConfig, isPending: isTesting } = useLLMConfigTest({
    llmKey: llmConfig?.llmKey,
  });

  const { form, handleSubmit, handleEnter } = useDataForm<LLMConfigSave>({
    values: llmConfig && {
      llmKey: llmConfig.llmKey,
      llmType: llmConfig.llmType,
      llmProvider: llmConfig.llmProvider,
      llmModel: llmConfig.llmModel,
      llmApiKey: "",
    },
    onValid: (data) => {
      if (!llmConfig) {
        confirm({
          content: translate(TRANSLATION_KEY.llm.message.LLM_SAVE_CONFIRM),
          onConfirm: () => {
            saveLLMConfig(data, {
              onSuccess: () => {
                toast({
                  type: "success",
                  message: translate(
                    TRANSLATION_KEY.llm.message.LLM_SAVE_SUCCESS,
                  ),
                });
                onClose?.();
              },
            });
          },
        });
        return;
      }

      if (!hasUpdateAction) return;

      confirm({
        content: translate(TRANSLATION_KEY.llm.message.LLM_SAVE_CONFIRM),
        onConfirm: () => {
          updateLLMConfig(
            {
              llmKey: data.llmKey,
              llmProvider: data.llmProvider,
              llmModel: data.llmModel,
              llmApiKey: data.llmApiKey,
            },
            {
              onSuccess: () => {
                form.resetField("llmApiKey");
                toast({
                  type: "success",
                  message: translate(
                    TRANSLATION_KEY.llm.message.LLM_SAVE_SUCCESS,
                  ),
                });
              },
            },
          );
        },
      });
    },
  });
  const { isDirty } = useFormState({ control: form.control });

  const handleCancelClick = () => {
    onClose?.();
  };

  const handleResetClick = () => {
    form.reset();
  };

  const handleTestClick = () => {
    testLLMConfig(undefined, {
      onSuccess: () => {
        toast({
          type: "success",
          message: translate(TRANSLATION_KEY.llm.message.LLM_TEST_SUCCESS),
        });
      },
    });
  };

  const handleDefaultClick = () => {
    confirm({
      content: translate(TRANSLATION_KEY.llm.message.DEFAULT_CONFIRM),
      onConfirm: () => {
        updateDefaultLLMConfig(undefined, {
          onSuccess: () => {
            toast({
              type: "success",
              message: translate(TRANSLATION_KEY.llm.message.DEFAULT_SUCCESS),
            });
          },
        });
      },
    });
  };

  const handleArchiveClick = () => {
    confirm({
      content: translate(TRANSLATION_KEY.llm.message.ARCHIVE_CONFIRM),
      onConfirm: () => {
        archiveLLMConfig(undefined, {
          onSuccess: () => {
            toast({
              type: "success",
              message: translate(TRANSLATION_KEY.llm.message.ARCHIVE_SUCCESS),
            });
          },
        });
      },
    });
  };

  const handleRestoreClick = () => {
    confirm({
      content: translate(TRANSLATION_KEY.llm.message.RESTORE_CONFIRM),
      onConfirm: () => {
        restoreLLMConfig(undefined, {
          onSuccess: () => {
            toast({
              type: "success",
              message: translate(TRANSLATION_KEY.llm.message.RESTORE_SUCCESS),
            });
          },
        });
      },
    });
  };

  const handleDeleteClick = () => {
    confirm({
      content: translate(TRANSLATION_KEY.common.message.DELETE_CONFIRM, {
        deleteTarget: TRANSLATION_KEY.llm.label.LLM_MODEL,
        deleteTargetValue: llmConfig?.llmModel ?? "",
      }),
      onConfirm: () => {
        deleteLLMConfig(undefined, {
          onSuccess: () => {
            toast({
              type: "success",
              message: translate(
                TRANSLATION_KEY.common.message.DELETE_SUCCESS,
                {
                  deleteTarget: TRANSLATION_KEY.llm.label.LLM_MODEL,
                  deleteTargetValue: llmConfig?.llmModel ?? "",
                },
              ),
            });
          },
        });
      },
    });
  };

  const isRegistered = !!llmConfig;
  const isArchived = llmConfig?.dataStatus === DataStatus.DISABLED;
  const isDefault = llmConfig?.isDefault ?? false;
  const readonly = isRegistered && (!hasUpdateAction || isArchived);
  const apiKeyGuideKey = isRegistered
    ? TRANSLATION_KEY.llm.message.API_KEY_KEEP_GUIDE
    : TRANSLATION_KEY.llm.message.API_KEY_GUIDE;
  const showDefaultButton = !isDefault;
  const testDisabledTooltip = (() => {
    if (isDirty && hasConnectionTestAction) {
      return {
        message: translate(TRANSLATION_KEY.llm.message.LLM_TEST_UNSAVED_GUIDE),
      };
    }
  })();

  return (
    <Flex direction="column" gap={3}>
      <DetailForm form={form} onEnter={handleEnter}>
        <DetailForm.Item
          title={translate(TRANSLATION_KEY.llm.label.LLM_KEY)}
          required
        >
          <Flex direction="column" gap={0.5} fullWidth>
            <TextInputField<LLMConfigSave, "llmKey">
              name="llmKey"
              label={translate(TRANSLATION_KEY.llm.label.LLM_KEY)}
              format={convertInputToKey}
              required
              readonly={isRegistered}
              maxLength={100}
            />
            <Text size="sm" color="secondary">
              {translate(TRANSLATION_KEY.llm.message.KEY_GUIDE)}
            </Text>
          </Flex>
        </DetailForm.Item>
        {!isRegistered && (
          <DetailForm.Item
            title={translate(TRANSLATION_KEY.llm.label.LLM_TYPE)}
            required
          >
            <SelectInputField<LLMConfigSave, "llmType">
              name="llmType"
              label={translate(TRANSLATION_KEY.llm.label.LLM_TYPE)}
              options={getCodeOptions("LLM_TYPE")}
              required
            />
          </DetailForm.Item>
        )}
        <DetailForm.Item
          title={translate(TRANSLATION_KEY.llm.label.LLM_PROVIDER)}
          required
        >
          <SelectInputField<LLMConfigSave, "llmProvider">
            name="llmProvider"
            label={translate(TRANSLATION_KEY.llm.label.LLM_PROVIDER)}
            options={getCodeOptions("LLM_PROVIDER")}
            required
            readonly={readonly}
          />
        </DetailForm.Item>
        <DetailForm.Item
          title={translate(TRANSLATION_KEY.llm.label.LLM_MODEL)}
          required
        >
          <Flex direction="column" gap={0.5} fullWidth>
            <TextInputField<LLMConfigSave, "llmModel">
              name="llmModel"
              label={translate(TRANSLATION_KEY.llm.label.LLM_MODEL)}
              required
              readonly={readonly}
              maxLength={200}
            />
            <Text size="sm" color="secondary">
              {translate(TRANSLATION_KEY.llm.message.MODEL_GUIDE)}
            </Text>
          </Flex>
        </DetailForm.Item>
        <DetailForm.Item
          title={translate(TRANSLATION_KEY.llm.label.LLM_API_KEY)}
          required={!isRegistered}
        >
          <Flex direction="column" gap={0.5} fullWidth>
            <TextInputField<LLMConfigSave, "llmApiKey">
              name="llmApiKey"
              label={translate(TRANSLATION_KEY.llm.label.LLM_API_KEY)}
              required={!isRegistered}
              readonly={readonly}
              maxLength={200}
              renderProps={{ type: "password" }}
            />
            <Text size="sm" color="secondary">
              {translate(apiKeyGuideKey)}
            </Text>
          </Flex>
        </DetailForm.Item>
      </DetailForm>
      {!isRegistered ? (
        <Flex justify="end" gap={2}>
          <Button type="button" status="cancel" onClick={handleCancelClick}>
            {translate(TRANSLATION_KEY.common.label.CANCEL)}
          </Button>
          <ActionButton
            actionCodes={[ACTION.ACT_LLM_CONFIG_CREATE]}
            type="button"
            status="submit"
            onClick={handleSubmit}
          >
            {translate(TRANSLATION_KEY.common.label.SAVE)}
          </ActionButton>
        </Flex>
      ) : isArchived ? (
        <Flex justify="end" gap={2}>
          <ActionButton
            actionCodes={[ACTION.ACT_LLM_CONFIG_DELETE]}
            type="button"
            status="caution"
            onClick={handleDeleteClick}
          >
            {translate(TRANSLATION_KEY.common.label.DELETE)}
          </ActionButton>
          <ActionButton
            actionCodes={[ACTION.ACT_LLM_CONFIG_RESTORE]}
            type="button"
            status="submit"
            onClick={handleRestoreClick}
          >
            {translate(TRANSLATION_KEY.llm.label.LLM_RESTORE)}
          </ActionButton>
        </Flex>
      ) : (
        <Flex justify="between" gap={2}>
          <Flex align="center" gap={2}>
            <ActionButton
              actionCodes={[ACTION.ACT_LLM_CONFIG_CONNECTION_TEST]}
              type="button"
              disabled={isDirty}
              loading={isTesting}
              disabledTooltip={testDisabledTooltip}
              onClick={handleTestClick}
            >
              {translate(TRANSLATION_KEY.llm.label.LLM_TEST)}
            </ActionButton>
            {showDefaultButton && (
              <ActionButton
                actionCodes={[ACTION.ACT_LLM_CONFIG_SET_DEFAULT]}
                type="button"
                onClick={handleDefaultClick}
              >
                {translate(TRANSLATION_KEY.llm.label.SET_DEFAULT)}
              </ActionButton>
            )}
            {isDirty && (
              <IconButton
                iconName="Refresh"
                variant="outlined"
                onClick={handleResetClick}
              />
            )}
          </Flex>
          <Flex gap={2}>
            <ActionButton
              actionCodes={[ACTION.ACT_LLM_CONFIG_ARCHIVE]}
              type="button"
              status="caution"
              disabled={isDefault}
              onClick={handleArchiveClick}
            >
              {translate(TRANSLATION_KEY.llm.label.LLM_ARCHIVE)}
            </ActionButton>
            <ActionButton
              actionCodes={[ACTION.ACT_LLM_CONFIG_DELETE]}
              type="button"
              status="caution"
              disabled={isDefault}
              onClick={handleDeleteClick}
            >
              {translate(TRANSLATION_KEY.common.label.DELETE)}
            </ActionButton>
            <ActionButton
              actionCodes={[ACTION.ACT_LLM_CONFIG_UPDATE]}
              type="button"
              status="submit"
              onClick={handleSubmit}
            >
              {translate(TRANSLATION_KEY.common.label.SAVE)}
            </ActionButton>
          </Flex>
        </Flex>
      )}
    </Flex>
  );
}
