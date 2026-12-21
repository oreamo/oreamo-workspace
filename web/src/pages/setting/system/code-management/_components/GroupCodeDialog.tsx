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
import { GroupCode } from "@/models/code-model";
import { DetailFormModal } from "@/pages/setting/system/_components/DetailFormModal";
import { useGroupCode } from "@/resources/code/useGroupCode";
import { useGroupCodeArchive } from "@/resources/code/useGroupCodeArchive";
import { useGroupCodeDelete } from "@/resources/code/useGroupCodeDelete";
import { useGroupCodeRestore } from "@/resources/code/useGroupCodeRestore";
import { useGroupCodeSave } from "@/resources/code/useGroupCodeSave";
import { useGroupCodeUpdate } from "@/resources/code/useGroupCodeUpdate";

interface GroupCodeDialogProps {
  open: boolean;
  groupCodeValue?: string;
  readonly?: boolean;
  onClose: () => void;
}

export function GroupCodeDialog({
  open,
  groupCodeValue,
  readonly = false,
  onClose,
}: GroupCodeDialogProps) {
  const { getCodeOptions: getOptions } = useCodeOptions(["DATA_STATUS"]);
  const { translate } = useTranslate();
  const { hasActions } = useAuthorization();

  const { data: groupCode, isEnabled: isEditMode } = useGroupCode({
    groupCode: groupCodeValue,
  });

  const isArchived = groupCode?.dataStatus === "ARCHIVED";
  const formReadonly = readonly || isArchived;
  const canArchive = hasActions([ACTION.ACT_GROUP_CODE_ARCHIVE]);
  const canRestore = hasActions([ACTION.ACT_GROUP_CODE_RESTORE]);
  const canDelete = hasActions([ACTION.ACT_GROUP_CODE_DELETE]);
  const { mutate: saveGroupCode } = useGroupCodeSave();
  const { mutate: updateGroupCode } = useGroupCodeUpdate({
    groupCode: groupCodeValue,
  });
  const { mutate: archiveGroupCode } = useGroupCodeArchive({
    groupCode: groupCodeValue,
  });
  const { mutate: restoreGroupCode } = useGroupCodeRestore({
    groupCode: groupCodeValue,
  });
  const { mutate: deleteGroupCode } = useGroupCodeDelete({
    groupCode: groupCodeValue,
  });

  const handleSubmit = (
    data: GroupCode,
    options: { onSuccess: () => void },
  ) => {
    const mutate = isEditMode ? updateGroupCode : saveGroupCode;

    mutate(data, options);
  };

  const handleArchive = (options: { onSuccess: () => void }) => {
    archiveGroupCode({ groupCode: groupCodeValue as string }, options);
  };

  const handleRestore = (options: { onSuccess: () => void }) => {
    restoreGroupCode({ groupCode: groupCodeValue as string }, options);
  };

  const handleDelete = (options: { onSuccess: () => void }) => {
    deleteGroupCode({ groupCode: groupCodeValue as string }, options);
  };

  return (
    <DetailFormModal<GroupCode>
      open={open}
      keyValue={groupCodeValue}
      labelKey={TRANSLATION_KEY.code.label.GROUP_CODE}
      formValue={groupCode}
      isEditMode={isEditMode}
      readonly={formReadonly}
      getTargetValue={(data) => data.groupCode}
      onSubmit={handleSubmit}
      archiveWarning={translate(
        TRANSLATION_KEY.code.message.GROUP_CODE_ARCHIVE_WARNING,
      )}
      deleteWarning={translate(
        TRANSLATION_KEY.code.message.GROUP_CODE_DELETE_WARNING,
      )}
      onArchive={canArchive ? handleArchive : undefined}
      onRestore={canRestore ? handleRestore : undefined}
      onDelete={canDelete ? handleDelete : undefined}
      onClose={onClose}
    >
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.code.label.GROUP_CODE)}
        required
      >
        <TextInputField<GroupCode, "groupCode">
          name="groupCode"
          label={translate(TRANSLATION_KEY.code.label.GROUP_CODE)}
          required
          readonly={isEditMode || formReadonly}
          maxLength={50}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.code.label.GROUP_CODE_NAME)}
        required
      >
        <TextInputField<GroupCode, "groupCodeName">
          name="groupCodeName"
          label={translate(TRANSLATION_KEY.code.label.GROUP_CODE_NAME)}
          required
          readonly={formReadonly}
          maxLength={100}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.common.label.DESCRIPTION)}
      >
        <TextareaField<GroupCode, "groupCodeDescription">
          name="groupCodeDescription"
          label={translate(TRANSLATION_KEY.common.label.DESCRIPTION)}
          readonly={formReadonly}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.common.label.SORT_ORDER)}
        required
      >
        <NumberInputField<GroupCode, "sortOrder">
          name="sortOrder"
          label={translate(TRANSLATION_KEY.common.label.SORT_ORDER)}
          required
          readonly={formReadonly}
          renderProps={{
            min: 1,
          }}
        />
      </DetailForm.Item>
      {isEditMode && (
        <DetailForm.Item
          title={translate(TRANSLATION_KEY.common.label.DATA_STATUS)}
        >
          <SelectInputField<GroupCode, "dataStatus">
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
