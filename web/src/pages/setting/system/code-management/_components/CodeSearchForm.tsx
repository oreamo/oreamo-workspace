import { BooleanInputField } from "@/components/data-form/components/BooleanInputField";
import { SearchForm } from "@/components/data-form/components/SearchForm";
import { SelectInputField } from "@/components/data-form/components/SelectInputField";
import { TextInputField } from "@/components/data-form/components/TextInputField";
import { useDataForm } from "@/components/data-form/hooks/useDataForm";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useTranslate } from "@/hooks/useTranslate";
import { GroupCodeSearch } from "@/models/code-model";

interface CodeSearchFormProps {
  onSearch: (groupCodeSearchValue: GroupCodeSearch) => void;
  onRefresh?: () => void;
}

export function CodeSearchForm({ onSearch, onRefresh }: CodeSearchFormProps) {
  const { translate } = useTranslate();

  const { form, handleSubmit, handleEnter } = useDataForm<GroupCodeSearch>({
    onValid: (data) => {
      onSearch(data);
    },
  });

  return (
    <SearchForm
      form={form}
      onSearch={handleSubmit}
      onRefresh={onRefresh}
      onEnter={handleEnter}
    >
      <SearchForm.Item>
        <TextInputField<GroupCodeSearch, "groupCodeName">
          name="groupCodeName"
          label={translate(TRANSLATION_KEY.code.label.GROUP_CODE_NAME)}
        />
      </SearchForm.Item>
      <SearchForm.Item>
        <TextInputField<GroupCodeSearch, "commonCodeName">
          name="commonCodeName"
          label={translate(TRANSLATION_KEY.code.label.COMMON_CODE_NAME)}
        />
      </SearchForm.Item>
      <SearchForm.Item>
        <BooleanInputField<GroupCodeSearch, "isUsed">
          name="isUsed"
          label={translate(TRANSLATION_KEY.common.label.IS_USED)}
        />
      </SearchForm.Item>
    </SearchForm>
  );
}
