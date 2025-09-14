function defineReporter(_aggregate, _output) {
    print("====== Report! ======")
    print("Aggregate: " + _aggregate);
    var counter = 0;
    while (counter < _aggregate.get('v1')) {
        print("counter=" + counter + ", v1=" + _aggregate.get('v1') + ", condition=" + (counter <= _aggregate.get('v1')));
        if (counter > 0) {
            _output.nextRecord();
        }
        _output.put('f1', _aggregate.get('f1'));
        _output.put('f2', _aggregate.get('f2'));
        _output.put('f3', _aggregate.get('f3'));
        _output.put('v1', counter);
        _output.put('v2', _aggregate.get('v2'));
        counter++;
    }
    print("Output: " + _output);
    return _output;
}