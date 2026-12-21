import { BooleanInputField } from "@/components/data-form/components/BooleanInputField";
import { SearchForm } from "@/components/data-form/components/SearchForm";
import { SelectInputField } from "@/components/data-form/components/SelectInputField";
import { TextInputField } from "@/components/data-form/components/TextInputField";
import { useDataForm } from "@/components/data-form/hooks/useDataForm";
import { TRANSLATION_KEY } from "@/constants/translation-constant";
import { useTranslate } from "@/hooks/useTranslate";
import { MenuSearch } from "@/models/menu-model";

interface MenuSearchFormProps {
  onSearch: (menuSearchValue: MenuSearch) => void;
  onRefresh?: () => void;
}

export function MenuSearchForm({ onSearch, onRefresh }: MenuSearchFormProps) {
  const { translate } = useTranslate();

  const { form, handleSubmit, handleEnter } = useDataForm<MenuSearch>({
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
        <TextInputField<MenuSearch, "menuName">
          name="menuName"
          label={translate(TRANSLATION_KEY.menu.label.MENU_NAME)}
        />
      </SearchForm.Item>
      <SearchForm.Item>
        <BooleanInputField<MenuSearch, "isUsed">
          name="isUsed"
          label={translate(TRANSLATION_KEY.common.label.IS_USED)}
        />
      </SearchForm.Item>
    </SearchForm>
  );
}
