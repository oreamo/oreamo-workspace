import { DetailForm } from "@/components/data-form/components/DetailForm";
import { NumberInputField } from "@/components/data-form/components/NumberInputField";
import { SelectInputField } from "@/components/data-form/components/SelectInputField";
import { TextareaField } from "@/components/data-form/components/TextareaField";
import { TextInputField } from "@/components/data-form/components/TextInputField";
import { ACTION } from "@/constants/action-constant";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useAuthorization } from "@/hooks/useAuthorization";
import { useCodeOptions } from "@/hooks/useCodeOptions";
import { useTranslate } from "@/hooks/useTranslate";
import { CommonCode } from "@/models/code-model";
import { DetailFormModal } from "@/pages/setting/system/_components/DetailFormModal";
import { useCommonCode } from "@/resources/code/useCommonCode";
import { useCommonCodeArchive } from "@/resources/code/useCommonCodeArchive";
import { useCommonCodeDelete } from "@/resources/code/useCommonCodeDelete";
import { useCommonCodeRestore } from "@/resources/code/useCommonCodeRestore";
import { useCommonCodeSave } from "@/resources/code/useCommonCodeSave";
import { useCommonCodeUpdate } from "@/resources/code/useCommonCodeUpdate";

interface CommonCodeDialogProps {
  open: boolean;
  groupCode: string;
  commonCodeValue?: string;
  readonly?: boolean;
  onClose: () => void;
}

export function CommonCodeDialog({
  open,
  groupCode,
  commonCodeValue,
  readonly = false,
  onClose,
}: CommonCodeDialogProps) {
  const { getCodeOptions: getOptions } = useCodeOptions(["DATA_STATUS"]);
  const { translate } = useTranslate();
  const { hasActions } = useAuthorization();

  const { data: commonCode, isEnabled: isEditMode } = useCommonCode({
    groupCode,
    commonCode: commonCodeValue,
  });

  const isArchived = commonCode?.dataStatus === "ARCHIVED";
  const formReadonly = readonly || isArchived;
  const canArchive = hasActions([ACTION.ACT_COMMON_CODE_ARCHIVE]);
  const canRestore = hasActions([ACTION.ACT_COMMON_CODE_RESTORE]);
  const canDelete = hasActions([ACTION.ACT_COMMON_CODE_DELETE]);

  const { mutate: saveCommonCode } = useCommonCodeSave();
  const { mutate: updateCommonCode } = useCommonCodeUpdate({
    commonCode: commonCodeValue,
  });
  const { mutate: archiveCommonCode } = useCommonCodeArchive({
    commonCode: commonCodeValue,
  });
  const { mutate: restoreCommonCode } = useCommonCodeRestore({
    commonCode: commonCodeValue,
  });
  const { mutate: deleteCommonCode } = useCommonCodeDelete({
    commonCode: commonCodeValue,
  });

  const handleSubmit = (
    data: CommonCode,
    options: { onSuccess: () => void },
  ) => {
    if (isEditMode) {
      updateCommonCode(
        {
          groupCode: data.groupCode,
          commonCode: data.commonCode,
          commonCodeName: data.commonCodeName,
          commonCodeDescription: data.commonCodeDescription,
        },
        options,
      );
      return;
    }

    saveCommonCode(data, options);
  };

  const handleArchive = (options: { onSuccess: () => void }) => {
    archiveCommonCode(
      { groupCode, commonCode: commonCodeValue as string },
      options,
    );
  };

  const handleRestore = (options: { onSuccess: () => void }) => {
    restoreCommonCode(
      { groupCode, commonCode: commonCodeValue as string },
      options,
    );
  };

  const handleDelete = (options: { onSuccess: () => void }) => {
    deleteCommonCode(
      { groupCode, commonCode: commonCodeValue as string },
      options,
    );
  };

  return (
    <DetailFormModal<CommonCode>
      open={open}
      keyValue={commonCodeValue}
      labelKey={TRANSLATION_KEY.code.label.COMMON_CODE}
      formValue={commonCode ?? ({ groupCode } as CommonCode)}
      isEditMode={isEditMode}
      readonly={formReadonly}
      getTargetValue={(data) => data.commonCode}
      onSubmit={handleSubmit}
      onArchive={canArchive ? handleArchive : undefined}
      onRestore={canRestore ? handleRestore : undefined}
      onDelete={canDelete ? handleDelete : undefined}
      onClose={onClose}
    >
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.code.label.GROUP_CODE)}
        required
      >
        <TextInputField<CommonCode, "groupCode">
          name="groupCode"
          label={translate(TRANSLATION_KEY.code.label.GROUP_CODE)}
          readonly
          required
          maxLength={50}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.code.label.COMMON_CODE)}
        required
      >
        <TextInputField<CommonCode, "commonCode">
          name="commonCode"
          label={translate(TRANSLATION_KEY.code.label.COMMON_CODE)}
          readonly={isEditMode || formReadonly}
          required
          maxLength={50}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.code.label.COMMON_CODE_NAME)}
        required
      >
        <TextInputField<CommonCode, "commonCodeName">
          name="commonCodeName"
          label={translate(TRANSLATION_KEY.code.label.COMMON_CODE_NAME)}
          required
          readonly={formReadonly}
          maxLength={100}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.common.label.DESCRIPTION)}
      >
        <TextareaField<CommonCode, "commonCodeDescription">
          name="commonCodeDescription"
          label={translate(TRANSLATION_KEY.common.label.DESCRIPTION)}
          readonly={formReadonly}
        />
      </DetailForm.Item>
      {!isEditMode && (
        <DetailForm.Item
          title={translate(TRANSLATION_KEY.common.label.SORT_ORDER)}
          required
        >
          <NumberInputField<CommonCode, "sortOrder">
            name="sortOrder"
            label={translate(TRANSLATION_KEY.common.label.SORT_ORDER)}
            required
            readonly={formReadonly}
            renderProps={{
              min: 1,
            }}
          />
        </DetailForm.Item>
      )}
      {isEditMode && (
        <DetailForm.Item
          title={translate(TRANSLATION_KEY.common.label.DATA_STATUS)}
        >
          <SelectInputField<CommonCode, "dataStatus">
            name="dataStatus"
            label={translate(TRANSLATION_KEY.common.label.DATA_STATUS)}
            readonly
            options={getOptions("DATA_STATUS")}
          />
        </DetailForm.Item>
      )}
    </DetailFormModal>
  );
}
