import { expect, test, vi, afterEach } from 'vitest';
import { cleanup, render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { Autocomplete } from '../src/Autocomplete';
afterEach(cleanup);
test('the printed test', async () => {
  const user = userEvent.setup(); const onChoose = vi.fn();
  render(<Autocomplete label="City" load={async () => ['Pune', 'Punjab']} onChoose={onChoose} />);
  await user.type(screen.getByRole('combobox', { name: 'City' }), 'pun');
  await user.click(await screen.findByRole('option', { name: 'Pune' }));     // waits until it's there
  expect(onChoose).toHaveBeenCalledWith('Pune');
});
