import { SearchForm } from "@/components/data-form/components/SearchForm";
import { SelectInputField } from "@/components/data-form/components/SelectInputField";
import { TextInputField } from "@/components/data-form/components/TextInputField";
import { useDataForm } from "@/components/data-form/hooks/useDataForm";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useActiveOptions } from "@/hooks/useActiveOptions";
import { useTranslate } from "@/hooks/useTranslate";
import { UserSearch } from "@/models/user-model";
import { useRoleInfos } from "@/resources/authority/useRoleInfos";

interface UserSearchFormProps {
  onSearch: (userSearchValue: Partial<UserSearch>) => void;
  onRefresh?: () => void;
}

export function UserSearchForm({ onSearch, onRefresh }: UserSearchFormProps) {
  const { activeOptions } = useActiveOptions();
  const { translate } = useTranslate();

  const { data: roleInfos = [] } = useRoleInfos();

  const { form, handleSubmit, handleEnter } = useDataForm<UserSearch>({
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
        <TextInputField<UserSearch, "username">
          name="username"
          label={translate(TRANSLATION_KEY.user.label.USERNAME)}
        />
      </SearchForm.Item>
      <SearchForm.Item>
        <SelectInputField<UserSearch, "roleCode">
          name="roleCode"
          label={translate(TRANSLATION_KEY.authority.label.ROLE)}
          options={roleInfos.map((roleInfo) => ({
            value: roleInfo.roleCode,
            label: roleInfo.roleName,
          }))}
        />
      </SearchForm.Item>
      <SearchForm.Item>
        <SelectInputField<UserSearch, "isActive">
          name="isActive"
          label={translate(TRANSLATION_KEY.common.label.IS_ACTIVE)}
          options={activeOptions}
        />
      </SearchForm.Item>
    </SearchForm>
  );
}
