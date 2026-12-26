// [order]
console.log('1');
setTimeout(() => console.log('2'), 0);
Promise.resolve().then(() => console.log('3'));
(async () => {
  console.log('4');
  await null;                    // everything after this line is a microtask
  console.log('5');
})();
queueMicrotask(() => console.log('6'));
console.log('7');
// [/order]
