import { DetailForm } from "@/components/data-form/components/DetailForm";
import { SelectInputField } from "@/components/data-form/components/SelectInputField";
import { TextareaField } from "@/components/data-form/components/TextareaField";
import { TextInputField } from "@/components/data-form/components/TextInputField";
import { ACTION } from "@/constants/action-constant";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useAuthorization } from "@/hooks/useAuthorization";
import { useCodeOptions } from "@/hooks/useCodeOptions";
import { useTranslate } from "@/hooks/useTranslate";
import { Translation } from "@/models/translation-model";
import { DetailFormModal } from "@/pages/setting/system/_components/DetailFormModal";
import { useTranslation } from "@/resources/translation/useTranslation";
import { useTranslationArchive } from "@/resources/translation/useTranslationArchive";
import { useTranslationDelete } from "@/resources/translation/useTranslationDelete";
import { useTranslationRestore } from "@/resources/translation/useTranslationRestore";
import { useTranslationSave } from "@/resources/translation/useTranslationSave";
import { useTranslationUpdate } from "@/resources/translation/useTranslationUpdate";

interface TranslationDialogProps {
  open: boolean;
  translationGroup?: string;
  translationType?: string;
  translationCode?: string;
  translationLocale?: string;
  readonly?: boolean;
  onClose: () => void;
}

export function TranslationDialog({
  open,
  translationGroup,
  translationType,
  translationCode,
  translationLocale,
  readonly = false,
  onClose,
}: TranslationDialogProps) {
  const { getCodeOptions: getOptions } = useCodeOptions([
    "DATA_STATUS",
    "TRANSLATION_GROUP",
    "TRANSLATION_TYPE",
    "TRANSLATION_LOCALE",
  ]);
  const { translate } = useTranslate();
  const { hasActions } = useAuthorization();

  const { data: translation, isEnabled: isEditMode } = useTranslation({
    translationGroup,
    translationType,
    translationCode,
    translationLocale,
  });

  const isArchived = translation?.dataStatus === "ARCHIVED";
  const formReadonly = readonly || isArchived;
  const canArchive = hasActions([ACTION.ACT_TRANSLATION_ARCHIVE]);
  const canRestore = hasActions([ACTION.ACT_TRANSLATION_RESTORE]);
  const canDelete = hasActions([ACTION.ACT_TRANSLATION_DELETE]);

  const { mutate: saveTranslation } = useTranslationSave();
  const { mutate: updateTranslation } = useTranslationUpdate({
    translationCode,
  });
  const { mutate: archiveTranslation } = useTranslationArchive({
    translationCode,
  });
  const { mutate: restoreTranslation } = useTranslationRestore({
    translationCode,
  });
  const { mutate: deleteTranslation } = useTranslationDelete({
    translationCode,
  });

  const handleSubmit = (
    data: Translation,
    options: { onSuccess: () => void },
  ) => {
    if (isEditMode) {
      updateTranslation(
        {
          translationGroup: data.translationGroup,
          translationType: data.translationType,
          translationCode: data.translationCode,
          translationLocale: data.translationLocale,
          translationContent: data.translationContent,
        },
        options,
      );
      return;
    }

    saveTranslation(data, options);
  };

  const handleArchive = (options: { onSuccess: () => void }) => {
    archiveTranslation(
      {
        translationGroup: translationGroup as string,
        translationType: translationType as string,
        translationCode: translationCode as string,
        translationLocale: translationLocale as string,
      },
      options,
    );
  };

  const handleRestore = (options: { onSuccess: () => void }) => {
    restoreTranslation(
      {
        translationGroup: translationGroup as string,
        translationType: translationType as string,
        translationCode: translationCode as string,
        translationLocale: translationLocale as string,
      },
      options,
    );
  };

  const handleDelete = (options: { onSuccess: () => void }) => {
    deleteTranslation(
      {
        translationGroup: translationGroup as string,
        translationType: translationType as string,
        translationCode: translationCode as string,
        translationLocale: translationLocale as string,
      },
      options,
    );
  };

  return (
    <DetailFormModal<Translation>
      open={open}
      keyValue={translationCode}
      labelKey={TRANSLATION_KEY.translation.label.TRANSLATION}
      formValue={
        translation ??
        ({
          translationGroup,
          translationType,
          translationCode,
          translationLocale,
        } as Translation)
      }
      isEditMode={isEditMode}
      readonly={formReadonly}
      getTargetValue={(data) => data.translationCode}
      onSubmit={handleSubmit}
      onArchive={canArchive ? handleArchive : undefined}
      onRestore={canRestore ? handleRestore : undefined}
      onDelete={canDelete ? handleDelete : undefined}
      onClose={onClose}
    >
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.translation.label.TRANSLATION_GROUP)}
        required
      >
        <SelectInputField<Translation, "translationGroup">
          name="translationGroup"
          label={translate(TRANSLATION_KEY.translation.label.TRANSLATION_GROUP)}
          required
          readonly={isEditMode || formReadonly}
          options={getOptions("TRANSLATION_GROUP")}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.translation.label.TRANSLATION_TYPE)}
        required
      >
        <SelectInputField<Translation, "translationType">
          name="translationType"
          label={translate(TRANSLATION_KEY.translation.label.TRANSLATION_TYPE)}
          required
          readonly={isEditMode || formReadonly}
          options={getOptions("TRANSLATION_TYPE")}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.translation.label.TRANSLATION_CODE)}
        required
      >
        <TextInputField<Translation, "translationCode">
          name="translationCode"
          label={translate(TRANSLATION_KEY.translation.label.TRANSLATION_CODE)}
          readonly={isEditMode || formReadonly}
          required
          maxLength={100}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.translation.label.TRANSLATION_LOCALE)}
        required
      >
        <SelectInputField<Translation, "translationLocale">
          name="translationLocale"
          label={translate(
            TRANSLATION_KEY.translation.label.TRANSLATION_LOCALE,
          )}
          required
          readonly={isEditMode || formReadonly}
          options={getOptions("TRANSLATION_LOCALE")}
        />
      </DetailForm.Item>
      <DetailForm.Item
        title={translate(TRANSLATION_KEY.translation.label.TRANSLATION_CONTENT)}
        required
      >
        <TextareaField<Translation, "translationContent">
          name="translationContent"
          label={translate(
            TRANSLATION_KEY.translation.label.TRANSLATION_CONTENT,
          )}
          required
          readonly={formReadonly}
        />
      </DetailForm.Item>
      {isEditMode && (
        <DetailForm.Item
          title={translate(TRANSLATION_KEY.common.label.DATA_STATUS)}
        >
          <SelectInputField<Translation, "dataStatus">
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
