function defineReporter(_aggregate, _output) {
    // print('REPORTER: ' + _aggregate);
    _output.put('used', _aggregate.get('used'));
    _output.put('subscriber_id', _aggregate.get('subscriber_id'));
    _output.put('cycle_day', _aggregate.get('cycle_day'));
    _output.put('datetime', _aggregate.get('datetime'));
    return _output;
}