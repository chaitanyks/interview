import { configureStore, createSlice } from '@reduxjs/toolkit';
import type { PayloadAction } from '@reduxjs/toolkit';

// [store]
const cart = createSlice({
  name: 'cart',
  initialState: {} as Record<string, number>,               // product → pieces
  reducers: {
    added(state, { payload: id }: PayloadAction<string>) {
      state[id] = (state[id] ?? 0) + 1;
    },
    removed(state, { payload: id }: PayloadAction<string>) { delete state[id]; },
  },
});
export const { added, removed } = cart.actions;
export const makeStore = () => configureStore({ reducer: { cart: cart.reducer } });
type RootState = ReturnType<ReturnType<typeof makeStore>['getState']>;
export const selectPieces = (s: RootState) => Object.values(s.cart).reduce((sum, n) => sum + n, 0);
// [/store]
