import {
  IconButton,
  IconButtonProps,
} from "@/components/common/button/IconButton";
import { useAuthorization } from "@/hooks/useAuthorization";

export interface ActionIconButtonProps extends IconButtonProps {
  actionCodes: string[];
}

export function ActionIconButton({
  actionCodes,
  ...iconButtonProps
}: ActionIconButtonProps) {
  const { hasActions } = useAuthorization();

  if (!hasActions(actionCodes)) {
    return null;
  }

  return <IconButton {...iconButtonProps} />;
}
