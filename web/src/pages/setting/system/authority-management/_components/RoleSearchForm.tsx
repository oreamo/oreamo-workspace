import { MultiSelectInputField } from "@/components/data-form/components/MultiSelectInputField";
import { SearchForm } from "@/components/data-form/components/SearchForm";
import { SelectInputField } from "@/components/data-form/components/SelectInputField";
import { TextInputField } from "@/components/data-form/components/TextInputField";
import { useDataForm } from "@/components/data-form/hooks/useDataForm";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useActiveOptions } from "@/hooks/useActiveOptions";
import { useTranslate } from "@/hooks/useTranslate";
import { RoleSearch } from "@/models/authority-model";
import { useActionInfos } from "@/resources/authority/useActionInfos";

interface RoleSearchFormProps {
  onSearch: (roleSearchValue: Partial<RoleSearch>) => void;
  onRefresh?: () => void;
}

export function RoleSearchForm({ onSearch, onRefresh }: RoleSearchFormProps) {
  const { activeOptions } = useActiveOptions();
  const { translate } = useTranslate();

  const { data: actionInfos = [] } = useActionInfos();

  const { form, handleSubmit, handleEnter } = useDataForm<RoleSearch>({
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
        <TextInputField<RoleSearch, "roleName">
          name="roleName"
          label={translate(TRANSLATION_KEY.authority.label.ROLE_NAME)}
        />
      </SearchForm.Item>
      <SearchForm.Item>
        <MultiSelectInputField<RoleSearch, "actionCodes">
          name="actionCodes"
          label={translate(TRANSLATION_KEY.authority.label.ACTION)}
          options={actionInfos.map((actionInfo) => ({
            value: actionInfo.actionCode,
            label: actionInfo.actionName,
          }))}
        />
      </SearchForm.Item>
      <SearchForm.Item>
        <SelectInputField<RoleSearch, "isActive">
          name="isActive"
          label={translate(TRANSLATION_KEY.common.label.IS_ACTIVE)}
          options={activeOptions}
        />
      </SearchForm.Item>
    </SearchForm>
  );
}
