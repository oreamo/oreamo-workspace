import { Button, ButtonProps } from "@/components/common/button/Button";
import { useAuthorization } from "@/hooks/useAuthorization";

export interface ActionButtonProps extends ButtonProps {
  actionCodes: string[];
}

export function ActionButton({
  actionCodes,
  ...buttonProps
}: ActionButtonProps) {
  const { hasActions } = useAuthorization();

  if (!hasActions(actionCodes)) {
    return null;
  }

  return <Button {...buttonProps} />;
}
